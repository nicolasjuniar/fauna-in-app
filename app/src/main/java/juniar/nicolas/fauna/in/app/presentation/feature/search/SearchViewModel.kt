package juniar.nicolas.fauna.`in`.app.presentation.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import juniar.nicolas.fauna.`in`.app.domain.model.AnimalSortOrder
import juniar.nicolas.fauna.`in`.app.domain.model.ConservationStatus
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonomyRank
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonomySelection
import juniar.nicolas.fauna.`in`.app.domain.usecase.GetAnimalListUseCase
import juniar.nicolas.fauna.`in`.app.domain.usecase.GetBookmarksUseCase
import juniar.nicolas.fauna.`in`.app.domain.usecase.ToggleBookmarkUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModel(
    private val getAnimalListUseCase: GetAnimalListUseCase,
    getBookmarksUseCase: GetBookmarksUseCase,
    private val toggleBookmarkUseCase: ToggleBookmarkUseCase,
) : ViewModel() {

    private val queryFlow = MutableStateFlow("")
    private val classFlow = MutableStateFlow<String?>(null)
    private val statusFlow = MutableStateFlow<ConservationStatus?>(null)
    private val endemicFlow = MutableStateFlow(false)
    private val sortFlow = MutableStateFlow(AnimalSortOrder.NAME_ASC)

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<SearchUiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<SearchUiEffect> = _uiEffect.receiveAsFlow()

    private data class FilterParams(
        val query: String,
        val className: String?,
        val status: ConservationStatus?,
        val onlyEndemic: Boolean,
        val sortOrder: AnimalSortOrder,
    )

    init {
        val filterFlow = combine(
            queryFlow,
            classFlow,
            statusFlow,
            endemicFlow,
            sortFlow,
        ) { query, className, status, onlyEndemic, sortOrder ->
            FilterParams(query, className, status, onlyEndemic, sortOrder)
        }

        combine(
            getAnimalListUseCase(),
            filterFlow.flatMapLatest { params ->
                getAnimalListUseCase(
                    query = params.query,
                    taxonomyFilter = params.className?.let {
                        TaxonomySelection(TaxonomyRank.CLASS, it)
                    },
                    statusFilter = params.status,
                    onlyIndonesianEndemic = params.onlyEndemic,
                    sortOrder = params.sortOrder,
                )
            },
            getBookmarksUseCase.observeIds(),
            filterFlow,
        ) { allAnimals, results, bookmarkedIds, params ->
            val classes = allAnimals.map { it.taxonomy.animalClass }.distinct().sorted()
            SearchUiState(
                query = params.query,
                selectedClass = params.className,
                selectedStatus = params.status,
                onlyEndemic = params.onlyEndemic,
                sortOrder = params.sortOrder,
                availableClasses = classes,
                results = results,
                bookmarkedIds = bookmarkedIds,
                isLoading = false,
            )
        }.onEach { newState ->
            _uiState.value = newState
        }.launchIn(viewModelScope)
    }

    fun onEvent(event: SearchUiEvent) {
        when (event) {
            is SearchUiEvent.OnQueryChange -> queryFlow.value = event.query
            is SearchUiEvent.OnClassSelected -> classFlow.update { current ->
                if (current == event.className) null else event.className
            }
            is SearchUiEvent.OnStatusSelected -> statusFlow.update { current ->
                if (current == event.status) null else event.status
            }
            is SearchUiEvent.OnEndemicToggle -> endemicFlow.value = event.enabled
            is SearchUiEvent.OnSortOrderChange -> sortFlow.value = event.sortOrder
            SearchUiEvent.OnResetFilters -> {
                queryFlow.value = ""
                classFlow.value = null
                statusFlow.value = null
                endemicFlow.value = false
                sortFlow.value = AnimalSortOrder.NAME_ASC
            }
            is SearchUiEvent.OnAnimalClick -> viewModelScope.launch {
                _uiEffect.send(SearchUiEffect.NavigateToDetail(event.animalId))
            }
            is SearchUiEvent.OnBookmarkToggle -> viewModelScope.launch {
                toggleBookmarkUseCase(event.animalId)
            }
        }
    }
}

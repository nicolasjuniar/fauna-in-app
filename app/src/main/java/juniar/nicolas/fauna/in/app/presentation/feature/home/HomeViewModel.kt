package juniar.nicolas.fauna.`in`.app.presentation.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import juniar.nicolas.fauna.`in`.app.domain.model.AnimalSortOrder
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
class HomeViewModel(
    private val getAnimalListUseCase: GetAnimalListUseCase,
    getBookmarksUseCase: GetBookmarksUseCase,
    private val toggleBookmarkUseCase: ToggleBookmarkUseCase,
) : ViewModel() {

    private val selectedClassFlow = MutableStateFlow<String?>(null)
    private val sortOrderFlow = MutableStateFlow(AnimalSortOrder.NAME_ASC)

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<HomeUiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<HomeUiEffect> = _uiEffect.receiveAsFlow()

    init {
        val filterFlow = combine(selectedClassFlow, sortOrderFlow) { className, sortOrder ->
            className to sortOrder
        }

        combine(
            getAnimalListUseCase(),
            filterFlow.flatMapLatest { (className, sortOrder) ->
                getAnimalListUseCase(
                    taxonomyFilter = className?.let {
                        TaxonomySelection(TaxonomyRank.CLASS, it)
                    },
                    sortOrder = sortOrder,
                )
            },
            getBookmarksUseCase.observeIds(),
            filterFlow,
        ) { allAnimals, filteredSpecies, bookmarkedIds, (selectedClass, sortOrder) ->
            val classFilters = allAnimals
                .groupBy { it.taxonomy.animalClass }
                .map { (className, members) ->
                    ClassFilterOption(
                        name = className,
                        phylum = members.first().taxonomy.phylum,
                        count = members.size,
                    )
                }
                .sortedByDescending { it.count }

            val selectedPhylum = classFilters.find { it.name == selectedClass }?.phylum

            HomeUiState(
                isLoading = false,
                species = filteredSpecies,
                totalSpeciesCount = allAnimals.size,
                selectedClass = selectedClass,
                selectedClassPhylum = selectedPhylum,
                sortOrder = sortOrder,
                classFilters = classFilters,
                bookmarkedIds = bookmarkedIds,
            )
        }.onEach { state ->
            _uiState.value = state
        }.launchIn(viewModelScope)
    }

    fun onEvent(event: HomeUiEvent) {
        when (event) {
            is HomeUiEvent.OnAnimalClick -> emitEffect(HomeUiEffect.NavigateToDetail(event.animalId))
            is HomeUiEvent.OnBookmarkToggle -> viewModelScope.launch {
                toggleBookmarkUseCase(event.animalId)
            }
            is HomeUiEvent.OnClassFilterClick -> selectedClassFlow.update { current ->
                if (event.className == null || current == event.className) null else event.className
            }
            is HomeUiEvent.OnSortOrderChange -> sortOrderFlow.value = event.sortOrder
            HomeUiEvent.OnOpenTaxonomyClick -> {
                val state = _uiState.value
                emitEffect(
                    HomeUiEffect.NavigateToTaxonomy(
                        phylum = state.selectedClassPhylum,
                        animalClass = state.selectedClass,
                    ),
                )
            }
            HomeUiEvent.OnSearchClick -> emitEffect(HomeUiEffect.NavigateToSearch)
            HomeUiEvent.OnSettingsClick -> emitEffect(HomeUiEffect.NavigateToSettings)
        }
    }

    private fun emitEffect(effect: HomeUiEffect) {
        viewModelScope.launch {
            _uiEffect.send(effect)
        }
    }
}

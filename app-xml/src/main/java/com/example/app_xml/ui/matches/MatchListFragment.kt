package com.example.app_xml.ui.matches

import android.os.Bundle
import android.view.View
import androidx.appcompat.widget.PopupMenu
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.app_xml.R
import com.example.app_xml.databinding.FragmentMatchListBinding
import com.example.core.viewmodel.MatchListUiState
import com.example.core.viewmodel.MatchListViewModel
import kotlinx.coroutines.launch

class MatchListFragment : Fragment(R.layout.fragment_match_list) {

    private val viewModel: MatchListViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentMatchListBinding.bind(view)

        val matchAdapter = MatchListAdapter { matchId ->
            openMatchDetail(matchId)
        }

        binding.rvMatches.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = matchAdapter
        }

        setupActions(binding)
        observeUiState(binding, matchAdapter)
    }

    private fun setupActions(binding: FragmentMatchListBinding) {
        binding.btnMore.setOnClickListener { anchor ->
            PopupMenu(requireContext(), anchor).apply {
                menuInflater.inflate(R.menu.menu_match_list, menu)
                setOnMenuItemClickListener { item ->
                    when (item.itemId) {
                        R.id.action_load_matches -> {
                            viewModel.loadMatches()
                            true
                        }
                        R.id.action_preview_empty -> {
                            viewModel.showEmptyState()
                            true
                        }
                        R.id.action_preview_error -> {
                            viewModel.showErrorState()
                            true
                        }
                        else -> false
                    }
                }
                show()
            }
        }

        binding.btnRetry.setOnClickListener {
            viewModel.retry()
        }
    }

    private fun observeUiState(
        binding: FragmentMatchListBinding,
        matchAdapter: MatchListAdapter
    ) {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    renderState(binding, matchAdapter, state)
                }
            }
        }
    }

    private fun renderState(
        binding: FragmentMatchListBinding,
        matchAdapter: MatchListAdapter,
        state: MatchListUiState
    ) {
        val isLoading = state is MatchListUiState.Idle || state is MatchListUiState.Loading
        binding.loadingView.isVisible = isLoading
        binding.rvMatches.isVisible = state is MatchListUiState.Success
        binding.emptyView.isVisible = state is MatchListUiState.Empty
        binding.errorView.isVisible = state is MatchListUiState.Error

        when (state) {
            is MatchListUiState.Success -> matchAdapter.submitList(state.matches)
            is MatchListUiState.Error -> binding.tvErrorMessage.text = state.message
            MatchListUiState.Idle,
            MatchListUiState.Loading,
            MatchListUiState.Empty -> Unit
        }
    }

    private fun openMatchDetail(matchId: Int) {
        startActivity(MatchDetailActivity.createIntent(requireContext(), matchId))
    }
}

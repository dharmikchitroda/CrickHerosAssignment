package com.example.app_xml.ui.scoring

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.app_xml.R
import com.example.app_xml.databinding.FragmentScoringBinding

class ScoringFragment : Fragment(R.layout.fragment_scoring) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentScoringBinding.bind(view)
        setupBallTimeline(binding)
        setupActions(binding)
    }

    private fun setupBallTimeline(binding: FragmentScoringBinding) {
        val ballAdapter = BallTimelineAdapter()
        binding.rvBallTimeline.apply {
            layoutManager = LinearLayoutManager(requireContext(), RecyclerView.HORIZONTAL, false)
            adapter = ballAdapter
        }

        ballAdapter.submitList(
            listOf(
                BallUiModel(0, getString(R.string.key_0), R.color.white),
                BallUiModel(1, getString(R.string.key_4), R.color.cric_orange),
                BallUiModel(2, getString(R.string.key_1), R.color.white),
                BallUiModel(3, getString(R.string.key_2), R.color.cric_ball_extra, getString(R.string.key_nb)),
                BallUiModel(4, getString(R.string.key_6), R.color.cric_ball_six),
                BallUiModel(5, getString(R.string.key_2), R.color.cric_ball_extra, getString(R.string.key_bye))
            )
        )
    }

    private fun setupActions(binding: FragmentScoringBinding) {
        binding.quickOptionsBar.setOnClickListener {
            if (childFragmentManager.findFragmentByTag(QuickOptBottomSheet.TAG) == null) {
                QuickOptBottomSheet().show(childFragmentManager, QuickOptBottomSheet.TAG)
            }
        }
    }
}

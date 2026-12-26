package com.example.app_xml.ui.matches

import android.content.res.ColorStateList
import android.graphics.Typeface
import android.text.SpannableString
import android.text.Spanned
import android.text.style.StyleSpan
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.app_xml.R
import com.example.app_xml.databinding.ItemMatchCardBinding
import com.example.core.model.response.MatchSummaryResponse

class MatchListAdapter(
    private val onMatchClick: (Int) -> Unit
) : ListAdapter<MatchSummaryResponse, MatchListAdapter.MatchViewHolder>(MatchDiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MatchViewHolder {
        val binding = ItemMatchCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MatchViewHolder(binding, onMatchClick)
    }

    override fun onBindViewHolder(holder: MatchViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class MatchViewHolder(
        private val binding: ItemMatchCardBinding,
        private val onMatchClick: (Int) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(match: MatchSummaryResponse) {
            val context = binding.root.context

            val teamsText = context.getString(R.string.match_teams_vs, match.teamA, match.teamB)
            val spannable = SpannableString(teamsText).apply {
                if (match.teamA.isNotEmpty()) {
                    setSpan(
                        StyleSpan(Typeface.BOLD),
                        0,
                        match.teamA.length,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                    )
                }
                if (match.teamB.isNotEmpty()) {
                    val startB = teamsText.length - match.teamB.length
                    if (startB >= 0) {
                        setSpan(
                            StyleSpan(Typeface.BOLD),
                            startB,
                            teamsText.length,
                            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                        )
                    }
                }
            }

            binding.tvTeams.text = spannable
            binding.tvStatus.text = match.status

            val badgeColorRes = if (match.status == STATUS_COMPLETED) {
                R.color.cric_green
            } else {
                R.color.cric_red
            }
            ViewCompat.setBackgroundTintList(
                binding.tvStatus,
                ColorStateList.valueOf(ContextCompat.getColor(context, badgeColorRes))
            )

            binding.tvScoreSummary.text = context.getString(
                R.string.match_score_in_overs,
                match.score,
                match.overs
            )

            binding.root.setOnClickListener { onMatchClick(match.id) }
        }
    }

    private object MatchDiffCallback : DiffUtil.ItemCallback<MatchSummaryResponse>() {
        override fun areItemsTheSame(
            oldItem: MatchSummaryResponse,
            newItem: MatchSummaryResponse
        ): Boolean = oldItem.id == newItem.id

        override fun areContentsTheSame(
            oldItem: MatchSummaryResponse,
            newItem: MatchSummaryResponse
        ): Boolean = oldItem == newItem
    }

    private companion object {
        const val STATUS_COMPLETED = "Completed"
    }
}

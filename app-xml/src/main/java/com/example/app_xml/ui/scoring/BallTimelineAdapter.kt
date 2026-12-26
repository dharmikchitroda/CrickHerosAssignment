package com.example.app_xml.ui.scoring

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.annotation.ColorRes
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.app_xml.databinding.ItemBallChipBinding

data class BallUiModel(
    val id: Int,
    val text: String,
    @param:ColorRes val bgColorRes: Int,
    val extraLabel: String? = null
)

class BallTimelineAdapter :
    ListAdapter<BallUiModel, BallTimelineAdapter.BallViewHolder>(BallDiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BallViewHolder {
        val binding = ItemBallChipBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return BallViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BallViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class BallViewHolder(
        private val binding: ItemBallChipBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(ball: BallUiModel) {
            binding.tvBallValue.text = ball.text
            val tintColor = ContextCompat.getColor(binding.root.context, ball.bgColorRes)
            ViewCompat.setBackgroundTintList(
                binding.tvBallValue,
                ColorStateList.valueOf(tintColor)
            )
            binding.tvBallExtra.isVisible = ball.extraLabel != null
            binding.tvBallExtra.text = ball.extraLabel.orEmpty()
        }
    }

    private object BallDiffCallback : DiffUtil.ItemCallback<BallUiModel>() {
        override fun areItemsTheSame(oldItem: BallUiModel, newItem: BallUiModel): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: BallUiModel, newItem: BallUiModel): Boolean =
            oldItem == newItem
    }
}

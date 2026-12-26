package com.example.app_xml.ui.scoring

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.app_xml.R
import com.example.app_xml.databinding.BottomSheetQuickOptionsBinding
import com.example.app_xml.databinding.ItemQuickShortcutBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class QuickOptBottomSheet : BottomSheetDialogFragment(R.layout.bottom_sheet_quick_options) {

    private var showMore = false

    override fun onStart() {
        super.onStart()
        val sheet = (dialog as? BottomSheetDialog)
            ?.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            ?: return
        sheet.setBackgroundColor(Color.TRANSPARENT)
        BottomSheetBehavior.from(sheet).apply {
            skipCollapsed = true
            state = BottomSheetBehavior.STATE_EXPANDED
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = BottomSheetQuickOptionsBinding.bind(view)
        showMore = savedInstanceState?.getBoolean(KEY_SHOW_MORE) ?: false

        val primaryShortcuts = resources.getStringArray(R.array.primary_shortcuts).toList()
        val extraShortcuts = resources.getStringArray(R.array.extra_shortcuts).toList()

        binding.rvPrimaryShortcuts.apply {
            layoutManager = GridLayoutManager(requireContext(), 3)
            adapter = ShortcutAdapter(primaryShortcuts) { dismiss() }
        }

        binding.rvExtraShortcuts.apply {
            layoutManager = GridLayoutManager(requireContext(), 3)
            adapter = ShortcutAdapter(extraShortcuts) { dismiss() }
        }

        updateMoreVisibility(binding)

        binding.btnToggleMore.setOnClickListener {
            showMore = !showMore
            updateMoreVisibility(binding)
        }
    }

    private fun updateMoreVisibility(binding: BottomSheetQuickOptionsBinding) {
        binding.extraDivider.isVisible = showMore
        binding.rvExtraShortcuts.isVisible = showMore
        binding.btnToggleMore.setText(
            if (showMore) R.string.show_less else R.string.more_shortcuts
        )
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_SHOW_MORE, showMore)
    }

    private class ShortcutAdapter(
        private val items: List<String>,
        private val onClick: () -> Unit
    ) : RecyclerView.Adapter<ShortcutAdapter.ShortcutViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ShortcutViewHolder {
            val binding = ItemQuickShortcutBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return ShortcutViewHolder(binding, onClick)
        }

        override fun onBindViewHolder(holder: ShortcutViewHolder, position: Int) {
            holder.bind(items[position])
        }

        override fun getItemCount(): Int = items.size

        class ShortcutViewHolder(
            private val binding: ItemQuickShortcutBinding,
            private val onClick: () -> Unit
        ) : RecyclerView.ViewHolder(binding.root) {

            fun bind(label: String) {
                binding.tvShortcutLabel.text = label
                binding.root.setOnClickListener { onClick() }
            }
        }
    }

    companion object {
        const val TAG = "QuickOptBottomSheet"
        private const val KEY_SHOW_MORE = "show_more"
    }
}

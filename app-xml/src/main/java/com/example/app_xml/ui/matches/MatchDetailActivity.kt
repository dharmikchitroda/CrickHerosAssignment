package com.example.app_xml.ui.matches

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.annotation.ColorInt
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.app_xml.R
import com.example.app_xml.databinding.ActivityMatchDetailBinding
import com.example.app_xml.databinding.ItemScoreTableRowBinding
import com.example.core.model.ui.MatchDetailUi
import com.example.core.viewmodel.MatchDetailUiState
import com.example.core.viewmodel.MatchDetailViewModel
import kotlinx.coroutines.launch

class MatchDetailActivity : AppCompatActivity() {

    private val viewModel: MatchDetailViewModel by viewModels()
    private lateinit var binding: ActivityMatchDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMatchDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val matchId = intent.getIntExtra(EXTRA_MATCH_ID, INVALID_MATCH_ID)

        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.btnRetry.setOnClickListener {
            viewModel.loadMatchDetail(matchId)
        }

        viewModel.loadMatchDetail(matchId)
        observeUiState()
    }

    private fun observeUiState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    renderState(state)
                }
            }
        }
    }

    private fun renderState(state: MatchDetailUiState) {
        val isLoading = state is MatchDetailUiState.Idle || state is MatchDetailUiState.Loading
        binding.loadingView.isVisible = isLoading
        binding.unavailableView.isVisible = state is MatchDetailUiState.Unavailable
        binding.errorView.isVisible = state is MatchDetailUiState.Error
        binding.scrollContent.isVisible = state is MatchDetailUiState.Success

        when (state) {
            is MatchDetailUiState.Error -> binding.tvErrorMessage.text = state.message
            is MatchDetailUiState.Success -> bindMatchDetail(state.detail)
            MatchDetailUiState.Idle,
            MatchDetailUiState.Loading,
            MatchDetailUiState.Unavailable -> Unit
        }
    }

    private fun bindMatchDetail(detail: MatchDetailUi) {
        binding.tvMatchTitle.text = getString(R.string.match_teams_vs, detail.teamA, detail.teamB)
        binding.tvTotal.text = getString(
            R.string.match_score_in_overs,
            detail.totalScore,
            detail.overs
        )

        val headerBg = ContextCompat.getColor(this, R.color.cric_table_header_bg)
        val headerTextColor = ContextCompat.getColor(this, R.color.cric_keypad_subtitle)
        val bodyTextColor = ContextCompat.getColor(this, R.color.cric_text_dark)

        binding.tvBattingTitle.text = getString(R.string.innings_title, detail.teamA)
        binding.battingHeader.root.setBackgroundColor(headerBg)
        bindRow(
            binding.battingHeader,
            listOf(
                getString(R.string.col_batsman),
                getString(R.string.col_runs),
                getString(R.string.col_balls),
                getString(R.string.col_strike_rate)
            ),
            headerTextColor
        )
        populateTableRows(
            container = binding.battingRowsContainer,
            rows = detail.battingRows.map {
                listOf(it.name, it.runs.toString(), it.balls.toString(), it.strikeRate)
            },
            textColor = bodyTextColor
        )

        binding.tvBowlingTitle.text = getString(R.string.bowling_title, detail.teamB)
        binding.bowlingHeader.root.setBackgroundColor(headerBg)
        bindRow(
            binding.bowlingHeader,
            listOf(
                getString(R.string.col_bowler),
                getString(R.string.col_overs),
                getString(R.string.col_wickets),
                getString(R.string.col_economy)
            ),
            headerTextColor
        )
        populateTableRows(
            container = binding.bowlingRowsContainer,
            rows = detail.bowlingRows.map {
                listOf(it.name, it.overs, it.wickets.toString(), it.economy)
            },
            textColor = bodyTextColor
        )

        binding.tvResult.text = detail.result
    }

    private fun populateTableRows(
        container: LinearLayout,
        rows: List<List<String>>,
        @ColorInt textColor: Int
    ) {
        container.removeAllViews()
        val dividerHeight = resources.displayMetrics.density.toInt().coerceAtLeast(1)
        val dividerColor = ContextCompat.getColor(this, R.color.cric_border_gray)

        rows.forEach { cells ->
            val rowBinding = ItemScoreTableRowBinding.inflate(layoutInflater, container, false)
            bindRow(rowBinding, cells, textColor)
            container.addView(rowBinding.root)

            val divider = View(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    dividerHeight
                )
                setBackgroundColor(dividerColor)
            }
            container.addView(divider)
        }
    }

    private fun bindRow(
        rowBinding: ItemScoreTableRowBinding,
        cells: List<String>,
        @ColorInt textColor: Int
    ) {
        val views: List<TextView> = listOf(
            rowBinding.tvCol1,
            rowBinding.tvCol2,
            rowBinding.tvCol3,
            rowBinding.tvCol4
        )
        views.forEachIndexed { index, textView ->
            textView.text = cells.getOrNull(index).orEmpty()
            textView.setTextColor(textColor)
        }
    }

    companion object {
        private const val EXTRA_MATCH_ID = "extra_match_id"
        private const val INVALID_MATCH_ID = -1

        fun createIntent(context: Context, matchId: Int): Intent {
            return Intent(context, MatchDetailActivity::class.java)
                .putExtra(EXTRA_MATCH_ID, matchId)
        }
    }
}

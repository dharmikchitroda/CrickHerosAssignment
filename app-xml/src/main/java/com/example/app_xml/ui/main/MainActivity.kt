package com.example.app_xml.ui.main

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.drawable.DrawableCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.app_xml.R
import com.example.app_xml.databinding.ActivityMainBinding
import com.example.app_xml.ui.matches.MatchListFragment
import com.example.app_xml.ui.scoring.ScoringFragment

class MainActivity : AppCompatActivity() {

    private companion object {
        const val KEY_ACTIVE_TAB = "active_tab"
        const val TAG_SCORING = "scoring"
        const val TAG_MATCHES = "matches"
    }
    private lateinit var binding: ActivityMainBinding
    private var activeTag: String = TAG_SCORING
    private val backCallback = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() {
            if (binding.bottomNav.selectedItemId != R.id.nav_scoring) {
                binding.bottomNav.selectedItemId = R.id.nav_scoring
            } else {
                switchTab(TAG_SCORING)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        activeTag = savedInstanceState?.getString(KEY_ACTIVE_TAB) ?: TAG_SCORING
        backCallback.isEnabled = activeTag != TAG_SCORING
        onBackPressedDispatcher.addCallback(this, backCallback)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .add(R.id.fragmentContainer, ScoringFragment(), TAG_SCORING)
                .commit()
        }

        binding.bottomNav.selectedItemId =
            if (activeTag == TAG_MATCHES) R.id.nav_matches else R.id.nav_scoring

        setupBottomNavIcons()

        binding.bottomNav.setOnItemSelectedListener { item ->
            val targetTag = if (item.itemId == R.id.nav_matches) TAG_MATCHES else TAG_SCORING
            switchTab(targetTag)
            true
        }
    }

    private fun setupBottomNavIcons() {
        // Keep Matches icon untinted (like Compose Color.Unspecified) while preserving tint on Scoring.
        val defaultIconTint = binding.bottomNav.itemIconTintList
        binding.bottomNav.itemIconTintList = null

        if (defaultIconTint != null) {
            val scoringItem = binding.bottomNav.menu.findItem(R.id.nav_scoring)
            val scoringIcon = scoringItem?.icon?.constantState?.newDrawable()?.mutate()?.let {
                DrawableCompat.wrap(it)
            }
            if (scoringIcon != null) {
                DrawableCompat.setTintList(scoringIcon, defaultIconTint)
                scoringItem.icon = scoringIcon
            }
        }
    }

    private fun switchTab(targetTag: String) {
        if (targetTag == activeTag) {
            backCallback.isEnabled = activeTag != TAG_SCORING
            return
        }

        val fm = supportFragmentManager
        val currentFragment = fm.findFragmentByTag(activeTag)
        var targetFragment = fm.findFragmentByTag(targetTag)

        val tx = fm.beginTransaction()
        if (currentFragment != null) tx.hide(currentFragment)

        if (targetFragment == null) {
            targetFragment = createFragment(targetTag)
            tx.add(R.id.fragmentContainer, targetFragment, targetTag)
        } else {
            tx.show(targetFragment)
        }
        tx.commit()
        activeTag = targetTag
        backCallback.isEnabled = activeTag != TAG_SCORING
    }

    private fun createFragment(tag: String): Fragment {
        return when (tag) {
            TAG_MATCHES -> MatchListFragment()
            else -> ScoringFragment()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_ACTIVE_TAB, activeTag)
    }

}

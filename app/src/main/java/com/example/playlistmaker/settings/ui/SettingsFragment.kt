package com.example.playlistmaker.settings.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import com.example.playlistmaker.App
import com.example.playlistmaker.R
import com.google.android.material.switchmaterial.SwitchMaterial
import org.koin.androidx.viewmodel.ext.android.viewModel

class SettingsFragment : Fragment() {

    private val viewModel: SettingsViewModel by viewModel()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_settings, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val themeSwitcher = view.findViewById<SwitchMaterial>(R.id.switchTheme)
        viewModel.observeDarkTheme().observe(viewLifecycleOwner) { isDarkTheme ->
            if (themeSwitcher.isChecked != isDarkTheme) {
                themeSwitcher.isChecked = isDarkTheme
            }
            (requireActivity().application as App).switchTheme(isDarkTheme)
        }
        themeSwitcher.setOnCheckedChangeListener { _, checked ->
            viewModel.onThemeSwitched(checked)
        }

        view.findViewById<LinearLayout>(R.id.btnShare).setOnClickListener {
            viewModel.onShareClicked()
        }
        view.findViewById<LinearLayout>(R.id.btnSupport).setOnClickListener {
            viewModel.onSupportClicked()
        }
        view.findViewById<LinearLayout>(R.id.btnAgreement).setOnClickListener {
            viewModel.onUserAgreementClicked()
        }
    }
}
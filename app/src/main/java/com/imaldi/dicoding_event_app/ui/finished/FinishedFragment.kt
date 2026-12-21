package com.imaldi.dicoding_event_app.ui.finished

import androidx.fragment.app.viewModels
import com.imaldi.dicoding_event_app.R
import com.imaldi.dicoding_event_app.ui.ViewModelFactory
import com.imaldi.dicoding_event_app.ui.common.BaseEventListFragment
import com.imaldi.dicoding_event_app.ui.common.EventListViewModel
import com.imaldi.dicoding_event_app.ui.common.FinishedViewModel

class FinishedFragment : BaseEventListFragment() {

    private val viewModel: FinishedViewModel by viewModels {
        ViewModelFactory.getInstance(requireContext())
    }

    override val titleRes: Int = R.string.finished_events
    override val subtitleRes: Int = R.string.finished_subtitle

    override fun provideViewModel(): EventListViewModel = viewModel
}

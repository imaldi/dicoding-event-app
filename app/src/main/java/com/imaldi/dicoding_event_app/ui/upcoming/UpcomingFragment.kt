package com.imaldi.dicoding_event_app.ui.upcoming

import androidx.fragment.app.viewModels
import com.imaldi.dicoding_event_app.R
import com.imaldi.dicoding_event_app.ui.ViewModelFactory
import com.imaldi.dicoding_event_app.ui.common.BaseEventListFragment
import com.imaldi.dicoding_event_app.ui.common.EventListViewModel
import com.imaldi.dicoding_event_app.ui.common.UpcomingViewModel

class UpcomingFragment : BaseEventListFragment() {

    private val viewModel: UpcomingViewModel by viewModels {
        ViewModelFactory.getInstance(requireContext())
    }

    override val titleRes: Int = R.string.upcoming_events
    override val subtitleRes: Int = R.string.upcoming_subtitle

    override fun provideViewModel(): EventListViewModel = viewModel
}

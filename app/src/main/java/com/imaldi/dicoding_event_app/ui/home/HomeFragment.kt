package com.imaldi.dicoding_event_app.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.imaldi.dicoding_event_app.data.Result
import com.imaldi.dicoding_event_app.data.remote.response.EventItem
import com.imaldi.dicoding_event_app.databinding.FragmentHomeBinding
import com.imaldi.dicoding_event_app.databinding.LayoutErrorStateBinding
import com.imaldi.dicoding_event_app.ui.ViewModelFactory
import com.imaldi.dicoding_event_app.ui.adapter.EventAdapter
import com.imaldi.dicoding_event_app.ui.detail.DetailActivity

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels {
        ViewModelFactory.getInstance(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val upcomingAdapter = EventAdapter(EventAdapter.LayoutType.HORIZONTAL, ::openEventDetail)
        binding.rvUpcoming.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = upcomingAdapter
        }

        val finishedAdapter = EventAdapter(EventAdapter.LayoutType.VERTICAL, ::openEventDetail)
        binding.rvFinished.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = finishedAdapter
        }

        binding.errorUpcoming.btnRetry.setOnClickListener {
            viewModel.loadUpcomingEvents(forceRefresh = true)
        }
        binding.errorFinished.btnRetry.setOnClickListener {
            viewModel.loadFinishedEvents(forceRefresh = true)
        }

        viewModel.upcomingEvents.observe(viewLifecycleOwner) { result ->
            renderSection(
                result = result,
                adapter = upcomingAdapter,
                recyclerView = binding.rvUpcoming,
                progressBar = binding.progressUpcoming,
                emptyView = binding.tvEmptyUpcoming,
                errorBinding = binding.errorUpcoming
            )
        }

        viewModel.finishedEvents.observe(viewLifecycleOwner) { result ->
            renderSection(
                result = result,
                adapter = finishedAdapter,
                recyclerView = binding.rvFinished,
                progressBar = binding.progressFinished,
                emptyView = binding.tvEmptyFinished,
                errorBinding = binding.errorFinished
            )
        }
    }

    private fun renderSection(
        result: Result<List<EventItem>>,
        adapter: EventAdapter,
        recyclerView: RecyclerView,
        progressBar: ProgressBar,
        emptyView: TextView,
        errorBinding: LayoutErrorStateBinding
    ) {
        when (result) {
            is Result.Loading -> {
                progressBar.isVisible = true
                recyclerView.isVisible = false
                emptyView.isVisible = false
                errorBinding.root.isVisible = false
            }
            is Result.Success -> {
                progressBar.isVisible = false
                errorBinding.root.isVisible = false
                val isEmpty = result.data.isEmpty()
                recyclerView.isVisible = !isEmpty
                emptyView.isVisible = isEmpty
                adapter.submitList(result.data)
            }
            is Result.Error -> {
                progressBar.isVisible = false
                recyclerView.isVisible = false
                emptyView.isVisible = false
                errorBinding.root.isVisible = true
                errorBinding.tvErrorMessage.text = result.message
            }
        }
    }

    private fun openEventDetail(event: EventItem) {
        val intent = Intent(requireContext(), DetailActivity::class.java).apply {
            putExtra(DetailActivity.EXTRA_EVENT_ID, event.id)
        }
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

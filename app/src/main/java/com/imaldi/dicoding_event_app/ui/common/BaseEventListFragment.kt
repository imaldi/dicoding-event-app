package com.imaldi.dicoding_event_app.ui.common

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.StringRes
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.imaldi.dicoding_event_app.data.Result
import com.imaldi.dicoding_event_app.databinding.FragmentEventListBinding
import com.imaldi.dicoding_event_app.ui.adapter.EventAdapter
import com.imaldi.dicoding_event_app.ui.detail.DetailActivity

abstract class BaseEventListFragment : Fragment() {

    private var _binding: FragmentEventListBinding? = null
    protected val binding get() = _binding!!

    @get:StringRes
    protected abstract val titleRes: Int

    @get:StringRes
    protected abstract val subtitleRes: Int

    protected abstract fun provideViewModel(): EventListViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEventListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvHeaderTitle.setText(titleRes)
        binding.tvHeaderSubtitle.setText(subtitleRes)

        val adapter = EventAdapter(EventAdapter.LayoutType.VERTICAL) { event ->
            val intent = Intent(requireContext(), DetailActivity::class.java).apply {
                putExtra(DetailActivity.EXTRA_EVENT_ID, event.id)
            }
            startActivity(intent)
        }

        binding.rvEvents.layoutManager = LinearLayoutManager(requireContext())
        binding.rvEvents.adapter = adapter

        val viewModel = provideViewModel()
        binding.errorState.btnRetry.setOnClickListener {
            viewModel.loadEvents(forceRefresh = true)
        }

        viewModel.events.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Result.Loading -> {
                    binding.progressBar.isVisible = true
                    binding.rvEvents.isVisible = false
                    binding.tvEmpty.isVisible = false
                    binding.errorState.root.isVisible = false
                }
                is Result.Success -> {
                    binding.progressBar.isVisible = false
                    binding.errorState.root.isVisible = false
                    val isEmpty = result.data.isEmpty()
                    binding.rvEvents.isVisible = !isEmpty
                    binding.tvEmpty.isVisible = isEmpty
                    adapter.submitList(result.data)
                }
                is Result.Error -> {
                    binding.progressBar.isVisible = false
                    binding.rvEvents.isVisible = false
                    binding.tvEmpty.isVisible = false
                    binding.errorState.root.isVisible = true
                    binding.errorState.tvErrorMessage.text = result.message
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

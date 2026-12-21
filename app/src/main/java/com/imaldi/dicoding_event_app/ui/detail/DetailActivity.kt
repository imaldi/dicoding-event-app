package com.imaldi.dicoding_event_app.ui.detail

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.core.text.HtmlCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import com.bumptech.glide.Glide
import com.imaldi.dicoding_event_app.R
import com.imaldi.dicoding_event_app.data.Result
import com.imaldi.dicoding_event_app.data.remote.response.EventItem
import com.imaldi.dicoding_event_app.databinding.ActivityDetailBinding
import com.imaldi.dicoding_event_app.ui.ViewModelFactory

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding

    private val viewModel: DetailViewModel by viewModels {
        ViewModelFactory.getInstance(this)
    }

    private var currentEvent: EventItem? = null
    private var isFavorite: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        val eventId = intent.getIntExtra(EXTRA_EVENT_ID, -1)
        if (eventId == -1) {
            finish()
            return
        }

        viewModel.loadEventDetail(eventId)
        binding.errorState.btnRetry.setOnClickListener {
            viewModel.loadEventDetail(eventId, forceRefresh = true)
        }

        viewModel.isFavorite(eventId).observe(this) { favorite ->
            isFavorite = favorite
            val iconRes = if (favorite) R.drawable.ic_favorite else R.drawable.ic_favorite_border
            binding.fabFavorite.setImageResource(iconRes)
        }

        binding.fabFavorite.setOnClickListener {
            currentEvent?.let { event ->
                viewModel.toggleFavorite(event, isFavorite)
            }
        }

        viewModel.eventDetail.observe(this) { result ->
            when (result) {
                is Result.Loading -> {
                    binding.progressBar.isVisible = true
                    binding.scrollContent.isVisible = false
                    binding.btnRegister.isVisible = false
                    binding.errorState.root.isVisible = false
                }
                is Result.Success -> {
                    binding.progressBar.isVisible = false
                    binding.scrollContent.isVisible = true
                    binding.btnRegister.isVisible = true
                    binding.errorState.root.isVisible = false
                    bindEventDetail(result.data)
                }
                is Result.Error -> {
                    binding.progressBar.isVisible = false
                    binding.scrollContent.isVisible = false
                    binding.btnRegister.isVisible = false
                    binding.errorState.root.isVisible = true
                    binding.errorState.tvErrorMessage.text = result.message
                }
            }
        }
    }

    private fun bindEventDetail(event: EventItem) {
        currentEvent = event
        binding.toolbar.title = event.name
        binding.tvEventName.text = event.name
        binding.tvEventOwner.text = getString(R.string.organizer_format, event.ownerName)
        binding.tvBeginTime.text = event.beginTime
        binding.tvRemainingQuota.text = getString(R.string.remaining_quota_format, event.remainingQuota)
        binding.tvDescription.text = HtmlCompat.fromHtml(
            event.description,
            HtmlCompat.FROM_HTML_MODE_LEGACY
        )

        val imageUrl = event.mediaCover.ifBlank { event.imageLogo }
        Glide.with(this)
            .load(imageUrl)
            .into(binding.ivEventCover)

        binding.btnRegister.setOnClickListener {
            openEventLink(event.link)
        }
    }

    private fun openEventLink(link: String) {
        if (link.isBlank()) {
            Toast.makeText(this, R.string.invalid_event_link, Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val intent = Intent(Intent.ACTION_VIEW, link.toUri())
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.invalid_event_link, Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        const val EXTRA_EVENT_ID = "extra_event_id"
    }
}

package com.northfield.waxmatrix

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.northfield.waxmatrix.ui.WaxAction
import com.northfield.waxmatrix.ui.WaxMatrixRoot
import com.northfield.waxmatrix.ui.WaxMatrixViewModel
import com.northfield.waxmatrix.ui.components.WaxDestination

class MainActivity : ComponentActivity() {

    private val viewModel: WaxMatrixViewModel by viewModels {
        WaxMatrixViewModel.factory((application as WaxMatrixApplication).container)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) {
            handleIntent(intent)
        }
        setContent {
            WaxMatrixRoot(viewModel = viewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        (application as WaxMatrixApplication).container.billingRepository.refreshPurchases()
    }

    private fun handleIntent(intent: Intent?) {
        if (intent == null) return
        when (intent.action) {
            "com.northfield.waxmatrix.ACTION_OPEN_DECK" ->
                viewModel.dispatch(WaxAction.SelectDestination(WaxDestination.DECK))
            "com.northfield.waxmatrix.ACTION_OPEN_GRADER" ->
                viewModel.dispatch(WaxAction.SelectDestination(WaxDestination.GRADER))
            Intent.ACTION_SEND -> {
                val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
                if (!sharedText.isNullOrBlank()) {
                    viewModel.handleIncomingShareText(sharedText)
                    return
                }
                val sharedImage = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(Intent.EXTRA_STREAM)
                }
                if (sharedImage != null) {
                    viewModel.handleIncomingShareImage(sharedImage)
                }
            }
        }
    }
}

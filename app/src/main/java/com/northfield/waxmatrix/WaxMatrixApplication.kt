package com.northfield.waxmatrix

import android.app.Application
import com.northfield.waxmatrix.data.ai.DeadwaxAiRepository
import com.northfield.waxmatrix.data.ai.FirebaseDeadwaxAiRepository
import com.northfield.waxmatrix.data.billing.BillingRepository
import com.northfield.waxmatrix.data.billing.PlayBillingRepository
import com.northfield.waxmatrix.data.export.PdfAppraisalGenerator
import com.northfield.waxmatrix.data.local.PreferencesStore
import com.northfield.waxmatrix.data.local.WaxMatrixDatabase
import com.northfield.waxmatrix.data.sync.CloudCrateSyncRepository
import com.northfield.waxmatrix.data.sync.FirebaseCloudCrateSyncRepository

class AppContainer(application: Application) {
    val database: WaxMatrixDatabase by lazy { WaxMatrixDatabase.build(application) }
    val preferencesStore: PreferencesStore by lazy { PreferencesStore(application) }
    val billingRepository: BillingRepository by lazy {
        PlayBillingRepository(application, preferencesStore).apply { start() }
    }
    val deadwaxAiRepository: DeadwaxAiRepository by lazy { FirebaseDeadwaxAiRepository(application) }
    val cloudSyncRepository: CloudCrateSyncRepository by lazy {
        FirebaseCloudCrateSyncRepository(application, preferencesStore)
    }
    val pdfAppraisalGenerator: PdfAppraisalGenerator by lazy { PdfAppraisalGenerator(application) }
}

class WaxMatrixApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

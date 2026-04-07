package com.buffup.sdk.ui.qr

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.util.DisplayMetrics
import android.view.View.GONE
import android.view.View.VISIBLE
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.buffup.sdk.R
import com.buffup.sdk.databinding.ActivityScanQrCodeBinding
import com.buffup.sdk.di.BuffKoinComponent
import com.buffup.sdk.ui.secondscreen.SecondScreenActivity
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import timber.log.Timber
import java.util.concurrent.Executors
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

@ExperimentalGetImage
class ScanQRCodeActivity : AppCompatActivity(), BuffKoinComponent {

    private lateinit var viewModel: ScanQRCodeViewModel
    private lateinit var binding: ActivityScanQrCodeBinding

    private var cameraProviderLiveData: MutableLiveData<ProcessCameraProvider>? = null

    private val processCameraProvider: LiveData<ProcessCameraProvider>
        get() {
            if (cameraProviderLiveData == null) {
                cameraProviderLiveData = MutableLiveData()
                val cameraProviderFuture =
                    ProcessCameraProvider.getInstance(this)
                cameraProviderFuture.addListener(
                    {
                        try {
                            cameraProviderLiveData!!.setValue(cameraProviderFuture.get())
                        } catch (e: Exception) {
                            Timber.d(e)
                            showInvalidCodeError()
                        }
                    },
                    ContextCompat.getMainExecutor(this)
                )
            }
            return cameraProviderLiveData!!
        }

    private var cameraProvider: ProcessCameraProvider? = null
    private var cameraSelector: CameraSelector? = null
    private var lensFacing = CameraSelector.LENS_FACING_BACK
    private var preview: Preview? = null
    private var imageAnalysis: ImageAnalysis? = null

    private val screenAspectRatio: Int
        get() {
            // Get screen metrics used to setup camera for full screen resolution
            val metrics = DisplayMetrics().also { binding.previewView.display.getRealMetrics(it) }
            return aspectRatio(metrics.widthPixels, metrics.heightPixels)
        }

    private val requestPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted: Boolean ->
            if (isGranted) {
                cameraPermissionGranted()
            } else {
                showCustomPermissionUI()
            }
        }

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        viewModel = ScanQRCodeViewModel()
        binding = ActivityScanQrCodeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.permissionButton.setOnClickListener {
            viewModel.onOpenSettingsButtonClicked()
        }
        bindObservers()
    }

    override fun onResume() {
        super.onResume()
        checkCameraPermission()
    }

    private fun setupCamera() {
        cameraSelector = CameraSelector.Builder().requireLensFacing(lensFacing).build()
        processCameraProvider
            .observe(this) { provider: ProcessCameraProvider? ->
                cameraProvider = provider
                bindCameraUseCases()
            }
    }

    private fun bindObservers() {
        viewModel.openSettingsLiveData.observe(this) {
            openSettings()
        }
        viewModel.invalidQrErrorLiveData.observe(this) {
            showInvalidCodeError()
            startCamera()
        }
        viewModel.navigateToSecondScreenApp.observe(this) {
            startActivity(SecondScreenActivity.createIntent(this, it))
            finish()
        }
    }

    private fun showInvalidCodeError() {
        binding.footerTextView.apply {
            setText(R.string.qr_notValid)
            setTextColor(
                ContextCompat.getColor(
                    this@ScanQRCodeActivity,
                    R.color.red
                )
            )
        }
    }

    private fun checkCameraPermission() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                cameraPermissionGranted()
            }
            ActivityCompat.shouldShowRequestPermissionRationale(
                this,
                Manifest.permission.CAMERA
            ) -> {
                showCustomPermissionUI()
            }
            else -> {
                requestPermissionLauncher.launch(
                    Manifest.permission.CAMERA
                )
            }
        }
    }

    private fun cameraPermissionGranted() {
        startCamera()
        binding.permissionNotGrantedContainer.visibility = GONE
    }

    private fun showCustomPermissionUI() {
        binding.permissionNotGrantedContainer.visibility = VISIBLE
        stopCamera()
    }

    private fun startCamera() {
        setupCamera()
    }

    private fun stopCamera() {
        preview?.let {
            cameraProvider?.unbind(it)
        }
        imageAnalysis?.let {
            cameraProvider?.unbind(it)
        }
    }

    override fun onPause() {
        super.onPause()
        stopCamera()
    }

    private fun openSettings() {
        Toast.makeText(this, packageName, Toast.LENGTH_SHORT).show()
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        val uri: Uri = Uri.fromParts("package", packageName, null)
        intent.data = uri
        startActivity(intent)
    }

    private fun bindCameraUseCases() {
        bindPreviewUseCase()
        bindAnalyseUseCase()
    }

    private fun bindPreviewUseCase() {
        if (cameraProvider == null) {
            return
        }
        cameraProvider?.unbind(preview)
        preview = Preview.Builder()
            .setTargetAspectRatio(screenAspectRatio)
            .setTargetRotation(binding.previewView.display.rotation)
            .build()
        preview?.let {
            it.setSurfaceProvider(binding.previewView.surfaceProvider)
            bindUseCaseToLifeCycle(it)
        }
    }

    private fun bindAnalyseUseCase() {
        val barcodeScanner: BarcodeScanner = BarcodeScanning.getClient()
        if (cameraProvider == null) {
            return
        }
        cameraProvider?.unbind(imageAnalysis)

        imageAnalysis = ImageAnalysis.Builder()
            .setTargetAspectRatio(screenAspectRatio)
            .setTargetRotation(binding.previewView.display.rotation)
            .build()
        val cameraExecutor = Executors.newSingleThreadExecutor()

        imageAnalysis?.let {
            it.setAnalyzer(cameraExecutor) { imageProxy ->
                processImageProxy(barcodeScanner, imageProxy)
            }
            bindUseCaseToLifeCycle(it)
        }
    }

    private fun bindUseCaseToLifeCycle(useCase: UseCase) {
        try {
            cameraProvider!!.bindToLifecycle(
                this,
                cameraSelector!!,
                useCase
            )
        } catch (e: Exception) {
            Timber.d(e)
            showInvalidCodeError()
        }
    }

    private fun processImageProxy(
        barcodeScanner: BarcodeScanner,
        imageProxy: ImageProxy
    ) {
        val inputImage =
            InputImage.fromMediaImage(imageProxy.image!!, imageProxy.imageInfo.rotationDegrees)

        barcodeScanner.process(inputImage)
            .addOnSuccessListener { barcodes ->
                barcodes.firstOrNull()?.let {
                    viewModel.handleQrContent(this.applicationContext, it.rawValue ?: "")
                    stopCamera()
                    imageProxy.close()
                    barcodeScanner.close()
                }
            }
            .addOnFailureListener {
                Timber.d(it)
                showInvalidCodeError()
            }.addOnCompleteListener {
                imageProxy.close()
            }
    }

    private fun aspectRatio(width: Int, height: Int): Int {
        val previewRatio = max(width, height).toDouble() / min(width, height)
        if (abs(previewRatio - RATIO_4_3) <= abs(previewRatio - RATIO_16_9)) {
            return AspectRatio.RATIO_4_3
        }
        return AspectRatio.RATIO_16_9
    }

    companion object {
        private const val RATIO_4_3 = 4.0 / 3.0
        private const val RATIO_16_9 = 16.0 / 9.0
    }
}

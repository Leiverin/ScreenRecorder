package com.volio.vn.boom_project.base

import android.app.Dialog
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.view.WindowManager
import android.widget.PopupWindow
import androidx.activity.OnBackPressedCallback
import androidx.annotation.LayoutRes
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.fragment.app.Fragment
import com.volio.vn.boom_project.utils.Constants.FULL_SCREEN
import com.volio.vn.boom_project.utils.popup.openPopup

/**
 * BaseFragment define một số function cơ bản
 *  - V: ViewDataBinding => Xử lý dataBinding cho fragment
 *  - E: BaseEvent => Tách xử lý các event của View sang 1 file khác, giảm thiểu code ở fragment
 *  - N: BaseNavigation => Mong muốn gộp các phần chuyển màn hình vào file này để dễ theo dõi cho team maintain
 *
 *  - getDataBundle(): Xử lý nhận dữ liệu của args ở đây, đảm bảo clean code
 *  - colorsStatusBar: Define màu của statusBar theo tên file Màn hình (eg: Homefragment -> HomeFragment.kt)
 *  - onBackPressed(): Xử lý backPress cho fragment, nếu return false sẽ tự popBackStack, return true thì tự xử lý
 */
abstract class BaseFragment<V : ViewDataBinding, N : BaseNavigation> :
    Fragment() {

    lateinit var binding: V
        private set

    val popupWindow by lazy { context?.let { PopupWindow() } }
    val dialogInfor by lazy { context?.let { Dialog(it) } }
    val dialogDelete by lazy { context?.let { Dialog(it) } }
    val dialogCancelEdit by lazy { context?.let { Dialog(it) } }

    abstract val navigation: N

    open var isUseBackPress = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        getDataBundle(arguments)
    }


    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (isUseBackPress) {
            requireActivity()
                .onBackPressedDispatcher
                .addCallback(this, object : OnBackPressedCallback(true) {
                    override fun handleOnBackPressed() {
                        if (!onBackPressed()) {
                            navigation.popBackStack()
                        }
                    }
                })
        }
    }


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DataBindingUtil.inflate(inflater, getLayoutId(), container, false)
        binding.lifecycleOwner = this
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observersData()
        onViewReady()
        initListener()
    }


    open fun getDataBundle(arguments: Bundle?) {

    }


    @LayoutRes
    abstract fun getLayoutId(): Int


    abstract fun observersData()


    open fun onViewReady() {

    }

    open fun initListener() {

    }

    override fun onResume() {
        super.onResume()
//        setFullScreen()
    }

    private fun setFullScreen() {
        if (!FULL_SCREEN) {
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            activity?.window?.insetsController?.hide(WindowInsets.Type.statusBars())
        } else {
            activity?.window?.setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
            )
        }
        activity?.window?.decorView?.apply {
            // Hide both the navigation bar and the status bar.
            // SYSTEM_UI_FLAG_FULLSCREEN is only available on Android 4.1 and higher, but as
            // a general rule, you should design your app to hide the status bar whenever you
            // hide the navigation bar.
            systemUiVisibility =
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_FULLSCREEN
        }
    }

    fun showPopup(
        isVideo: Boolean, view: View,
        info: () -> Unit,
        edit: () -> Unit,
        delete: () -> Unit,
        share: () -> Unit
    ) {
        context?.let {
            popupWindow?.openPopup(it, view, isVideo,
                { info.invoke() },
                { edit.invoke() },
                { delete.invoke() },
                { share.invoke() })
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        if (popupWindow?.isShowing == true) {
            popupWindow?.dismiss()
        }
        if (dialogInfor?.isShowing == true) {
            dialogInfor?.dismiss()
        }
        if (dialogDelete?.isShowing == true) {
            dialogDelete?.dismiss()
        }
        if (dialogCancelEdit?.isShowing == true) {
            dialogCancelEdit?.dismiss()
        }
    }

    /**
     * Xử lý backPress cho fragment, nếu return false sẽ tự popBackStack, return true thì tự xử lý
     */
    open fun onBackPressed(): Boolean {
        return false
    }

    abstract fun screenName(): String

}
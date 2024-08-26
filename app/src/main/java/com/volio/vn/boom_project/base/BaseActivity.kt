package com.volio.vn.boom_project.base

import android.os.Bundle
import androidx.annotation.LayoutRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavDirections
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController

abstract class BaseActivity<T: ViewDataBinding>: AppCompatActivity() {

    protected lateinit var binding: T

    @LayoutRes
    protected abstract fun layoutRes(): Int

    protected abstract fun initView()

    protected abstract fun observeData()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, layoutRes())
        binding.lifecycleOwner = this
        initView()
        observeData()
    }

    override fun onResume() {
        super.onResume()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
    }

    private fun hideNavigationSystem(){
        WindowCompat.getInsetsController(window, binding.root).let {
            it.hide(WindowInsetsCompat.Type.navigationBars())
            it.hide(WindowInsetsCompat.Type.statusBars())
            it.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    protected lateinit var navController: NavController

    private val currentNavDestination: NavDestination?
        get() {
            return navController?.currentDestination
        }


    private var defaultLifecycleObserver: DefaultLifecycleObserver? = null


    /**
     * Xử lý chuyển màn hình
     * @param currentNavId -> truyền vào id màn hình hiện tại để kiểm tra xem có đúng đang đứng ở màn hình hiện tại k
     * @param directions -> đích cần đến (đã bao gồm param rồi nhé)
     */
    fun navigateTo(
        currentNavId: Int,
        directions: NavDirections,
        navOptions: NavOptions? = null,
        navOnResumed: Boolean = true
    ) {
        fun executeNavigate(onDone: () -> Unit = {}) {
            if (navController != null && currentNavDestination?.id == currentNavId) {
                navController?.addOnDestinationChangedListener(object :
                    NavController.OnDestinationChangedListener {
                    override fun onDestinationChanged(
                        controller: NavController,
                        destination: NavDestination,
                        arguments: Bundle?
                    ) {
                        if (destination.id != currentNavId) {
                            navController?.removeOnDestinationChangedListener(this)
                            onDone()
                        }

                    }

                })
                navController?.navigate(directions, navOptions)
                return
            }
        }

        if (!navOnResumed) {
            executeNavigate()
        } else {
            val lifeCycleState = lifecycle.currentState
            if (lifeCycleState != Lifecycle.State.RESUMED) {
                if (defaultLifecycleObserver != null) {
                    lifecycle.removeObserver(defaultLifecycleObserver!!)
                }
                if (currentNavDestination?.id == currentNavId) {
                    defaultLifecycleObserver = object : DefaultLifecycleObserver {
                        override fun onResume(owner: LifecycleOwner) {
                            super.onResume(owner)
                            lifecycle.removeObserver(this)
                            executeNavigate()
                        }
                    }
                    lifecycle.addObserver(defaultLifecycleObserver as DefaultLifecycleObserver)
                    executeNavigate(onDone = {
                        if (defaultLifecycleObserver != null) {
                            lifecycle.removeObserver(defaultLifecycleObserver as DefaultLifecycleObserver)
                        }
                    })
                }
            }else{
                executeNavigate()
            }
        }
    }

    fun popBackStack() {
        navController?.popBackStack()
    }

    fun popBackStack(currentNavId: Int,inclusive:Boolean) {
        navController?.popBackStack(currentNavId, inclusive = inclusive)
    }

}
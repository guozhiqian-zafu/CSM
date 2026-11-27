package com.csm.market.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.csm.market.BuildConfig
import com.csm.market.R
import com.csm.market.databinding.FragmentProfileBinding
import com.csm.market.ui.common.Interactions
import kotlinx.coroutines.launch

/**
 * 「我的」页：渐变头部 + 三个统计数字 + 我的发布 / 我的留言 / 设置。
 * 这些入口会在伴生模块（桌面小组件）联调时复用同一套统计接口。
 */
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by viewModels { ProfileViewModel.Factory }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val comingSoon = View.OnClickListener {
            Toast.makeText(requireContext(), R.string.feature_coming_soon, Toast.LENGTH_SHORT).show()
        }
        binding.itemMyListings.setOnClickListener {
            findNavController().navigate(R.id.action_profile_to_my_listings)
        }
        binding.itemMyMessages.setOnClickListener {
            findNavController().navigate(R.id.action_profile_to_conversations)
        }
        binding.itemSettings.setOnClickListener(comingSoon)
        binding.btnLogin.setOnClickListener(comingSoon)

        // 三个入口按下时轻微缩放，和首页卡片的手感保持一致
        Interactions.pressScale(binding.itemMyListings, binding.itemMyMessages, binding.itemSettings, binding.btnLogin)

        binding.tvAvatar.text = "游"
        binding.tvVersion.text = getString(R.string.profile_version, BuildConfig.VERSION_NAME)
        binding.tvNickname.text = getString(R.string.profile_guest)
        binding.tvSubtitle.text = getString(R.string.profile_guest_desc)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.stats.collect { stats ->
                    binding.tvStatListings.text = stats.listings.toString()
                    binding.tvStatFavorites.text = stats.favorites.toString()
                    binding.tvStatMessages.text = stats.unread.toString()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // 从「我的发布」下架或从收藏页返回后，数字要跟着变
        viewModel.refresh()
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
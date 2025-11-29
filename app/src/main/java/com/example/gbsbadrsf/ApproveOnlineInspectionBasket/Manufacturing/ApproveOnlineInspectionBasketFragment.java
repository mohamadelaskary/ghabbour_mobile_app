    package com.example.gbsbadrsf.ApproveOnlineInspectionBasket;

import androidx.lifecycle.ViewModelProvider;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.gbsbadrsf.R;
import com.example.gbsbadrsf.databinding.FragmentApproveOnlineInspectionBasketBinding;

    public class ApproveOnlineInspectionBasketFragment extends Fragment {

    private ApproveOnlineInspectionBasketViewModel viewModel;

    public static ApproveOnlineInspectionBasketFragment newInstance() {
        return new ApproveOnlineInspectionBasketFragment();
    }

    private FragmentApproveOnlineInspectionBasketBinding binding;
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentApproveOnlineInspectionBasketBinding.inflate(inflater,container,false);
        return binding.getRoot();
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ApproveOnlineInspectionBasketViewModel.class);
    }

}
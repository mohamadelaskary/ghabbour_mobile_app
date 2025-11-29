package com.example.gbsbadrsf.ApproveOnlineInspectionBasket.Paint;

import androidx.lifecycle.ViewModelProvider;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.gbsbadrsf.R;

public class ApproveOnlineInspectionBasketWeldingFragment extends Fragment {

    private ApproveOnlineInspectionBasketWeldingViewModel mViewModel;

    public static ApproveOnlineInspectionBasketWeldingFragment newInstance() {
        return new ApproveOnlineInspectionBasketWeldingFragment();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_approve_online_inspection_basket_welding, container, false);
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        mViewModel = new ViewModelProvider(this).get(ApproveOnlineInspectionBasketWeldingViewModel.class);
        // TODO: Use the ViewModel
    }

}
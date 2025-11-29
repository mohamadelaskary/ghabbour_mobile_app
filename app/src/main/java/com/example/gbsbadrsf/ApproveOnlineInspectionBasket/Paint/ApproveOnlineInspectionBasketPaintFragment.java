package com.example.gbsbadrsf.ApproveOnlineInspectionBasket.Welding;

import androidx.lifecycle.ViewModelProvider;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.gbsbadrsf.R;

public class ApproveOnlineInspectionBasketPaintFragment extends Fragment {

    private ApproveOnlineInspectionBasketPaintViewModel mViewModel;

    public static ApproveOnlineInspectionBasketPaintFragment newInstance() {
        return new ApproveOnlineInspectionBasketPaintFragment();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_approve_online_inspection_basket_paint, container, false);
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        mViewModel = new ViewModelProvider(this).get(ApproveOnlineInspectionBasketPaintViewModel.class);
        // TODO: Use the ViewModel
    }

}
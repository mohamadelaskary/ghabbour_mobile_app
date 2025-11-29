package com.example.gbsbadrsf.welding.weldingsignoff.SignOffPprList;

import static com.example.gbsbadrsf.MyMethods.Tools.changeTitle;

import androidx.lifecycle.ViewModelProvider;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.gbsbadrsf.MyMethods.SetUpBarCodeReader;
import com.example.gbsbadrsf.MyMethods.SetUpBarCodeReaderInterMec;
import com.example.gbsbadrsf.R;
import com.example.gbsbadrsf.databinding.FragmentSignOffPprListBinding;
import com.honeywell.aidc.BarcodeFailureEvent;
import com.honeywell.aidc.BarcodeReadEvent;
import com.honeywell.aidc.BarcodeReader;
import com.honeywell.aidc.TriggerStateChangeEvent;
import com.intermec.aidc.BarcodeReadListener;

public class SignOffPprListFragment extends Fragment implements BarcodeReader.BarcodeListener,
        BarcodeReader.TriggerListener, BarcodeReadListener {

    private SignOffPprListViewModel mViewModel;

    public static SignOffPprListFragment newInstance() {
        return new SignOffPprListFragment();
    }
    private FragmentSignOffPprListBinding binding;
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSignOffPprListBinding.inflate(inflater,container,false);
        return binding.getRoot();
    }

    private SetUpBarCodeReader barcodeReader;
    private SetUpBarCodeReaderInterMec barcodeReaderInterMec;
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        barcodeReader = new SetUpBarCodeReader(this,this);
        barcodeReaderInterMec = new SetUpBarCodeReaderInterMec(this);
    }

    @Override
    public void onResume() {
        super.onResume();
        barcodeReader.onResume();

    }

    @Override
    public void onPause() {
        super.onPause();
        barcodeReader.onPause();
        barcodeReaderInterMec.onPause();
    }

    @Override
    public void onBarcodeEvent(BarcodeReadEvent barcodeReadEvent) {
        requireActivity().runOnUiThread(()->{

        });
    }

    @Override
    public void onFailureEvent(BarcodeFailureEvent barcodeFailureEvent) {

    }

    @Override
    public void onTriggerEvent(TriggerStateChangeEvent triggerStateChangeEvent) {
        barcodeReader.onTrigger(triggerStateChangeEvent);
    }

    @Override
    public void barcodeRead(com.intermec.aidc.BarcodeReadEvent barcodeReadEvent) {
        requireActivity().runOnUiThread(()->{

        });
    }
}
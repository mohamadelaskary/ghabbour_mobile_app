package com.example.gbsbadrsf.BottomSheets;

import static com.example.gbsbadrsf.MyMethods.Tools.clearInputLayoutError;
import static com.example.gbsbadrsf.MyMethods.Tools.containsOnlyDigits;
import static com.example.gbsbadrsf.MyMethods.Tools.warningDialog;
import static com.example.gbsbadrsf.Util.Constant.tolerance;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.lifecycle.ViewModelStoreOwner;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.gbsbadrsf.CustomChoiceDialog;
import com.example.gbsbadrsf.Model.Basket;
import com.example.gbsbadrsf.Manfacturing.machinesignoff.MachineStop.BasketsAdapter;
import com.example.gbsbadrsf.Manfacturing.machinesignoff.OnBasketRemoved;
import com.example.gbsbadrsf.MyMethods.SetUpBarCodeReader2;
import com.example.gbsbadrsf.MyMethods.SetUpBarCodeReaderInterMec2;
import com.example.gbsbadrsf.R;
import com.example.gbsbadrsf.databinding.AddNotBulkBasketsBottomSheetBinding;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.honeywell.aidc.BarcodeFailureEvent;
import com.honeywell.aidc.BarcodeReadEvent;
import com.honeywell.aidc.BarcodeReader;
import com.honeywell.aidc.TriggerStateChangeEvent;
import com.intermec.aidc.BarcodeReadListener;

import java.util.ArrayList;
import java.util.List;

public class AddNotBulkBasketsBottomSheetQuality extends BottomSheetDialogFragment implements OnBasketRemoved, BarcodeReadListener, BarcodeReader.BarcodeListener, BarcodeReader.TriggerListener {

    private List<Basket> basketList;
    private List<String> basketCodes = new ArrayList<>();
    private AddBasketsViewModel viewModel;
    private Integer totalQty;
    private String jobOrderId;
    private String operationId;
    private String childId;
    private final boolean isBulk = false;
    private boolean fullQty;
    private int totalBasketsQty;
    private int minQty;
    private int maxQty;

    public void setFullQty(boolean fullQty) {
        this.fullQty = fullQty;
    }

    private SetUpBarCodeReader2 barCodeReader;
    private SetUpBarCodeReaderInterMec2 barCodeReaderInterMec;
    private AddNotBulkBasketsBottomSheetQuality.OnAddBasketsBottomSheetButtonsClicked onAddBasketsBottomSheetButtonsClicked;


    public void setBasketList(List<Basket> basketList) {
        this.basketList = basketList;
        basketCodes.clear();
        for (Basket basket : basketList) {
            basketCodes.add(basket.getBasketCode());
        }
    }

    public void setTotalQty(Integer totalQty) {
        this.totalQty = totalQty;
    }

    public void setJobOrderId(String jobOrderId) {
        this.jobOrderId = jobOrderId;
    }

    public void setOperationId(String operationId) {
        this.operationId = operationId;
    }

    public void setChildId(String childId) {
        this.childId = childId;
    }


    public AddNotBulkBasketsBottomSheetQuality(ViewModelStoreOwner owner, AddNotBulkBasketsBottomSheetQuality.OnAddBasketsBottomSheetButtonsClicked onAddBasketsBottomSheetButtonsClicked) {
        viewModel = new ViewModelProvider(owner).get(AddBasketsViewModel.class);
        this.onAddBasketsBottomSheetButtonsClicked = onAddBasketsBottomSheetButtonsClicked;
        barCodeReader = new SetUpBarCodeReader2(this,this);
        barCodeReaderInterMec = new SetUpBarCodeReaderInterMec2(this);

    }

    private AddNotBulkBasketsBottomSheetBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = AddNotBulkBasketsBottomSheetBinding.inflate(inflater,container,false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        fillData();
        setUnBulkViews();
        setupBasketsRecyclerview();
        observeBasketStatus();
        clearInputLayoutError(binding.basketcodeEdt);
        clearInputLayoutError(binding.basketQty);
        handleListeners();
        handleTableTitle();
    }

    private void handleBasketEditTextActionGo(String basketCode) {
        String basketQty  = binding.basketQty.getEditText().getText().toString().trim();
        if (!basketQty.isEmpty()){
            if (containsOnlyDigits(basketQty)){
                    if (Integer.parseInt(basketQty) <= Integer.parseInt(getRemaining()) && Integer.parseInt(basketQty) > 0) {
                        if (!basketCode.isEmpty()) {
                            if (basketList.isEmpty()) {
                                viewModel.checkBasketEmpty(basketCode,"0",childId,jobOrderId,operationId);
                            } else {
                                if (!basketCodes.contains(basketCode))  {
                                    viewModel.checkBasketEmpty(basketCode,"0",childId,jobOrderId,operationId);
                                } else {
                                    binding.basketcodeEdt.setError(getString(R.string.basket_added_previously));
                                }

                            }
                        } else {
                            binding.basketcodeEdt.setError(getString(R.string.please_scan_or_enter_a_valid_basket_code));
                        }
                    } else {
                        binding.basketQty.setError(getString(R.string.basket_qty_must_be_equal_or_less_than_remaining_qty_and_more_than_0));
                        binding.basketcodeEdt.getEditText().setText("");
                    }
            } else {
                binding.basketQty.setError(getString(R.string.basket_qty_must_contain_only_digits));
                binding.basketcodeEdt.getEditText().setText("");
            }
        } else {
            binding.basketQty.setError(getString(R.string.please_enter_basket_qty_first_and_scan_basket_again));
            binding.basketcodeEdt.getEditText().setText("");
        }
    }
    private void observeBasketStatus() {
        viewModel.getCheckBasketEmpty().observe(getViewLifecycleOwner(), responseStatus -> {
            if (responseStatus != null){
                String statusMessage= responseStatus.getStatusMessage();
                if (responseStatus.getIsSuccess()) {
                        addBasketIfNotBulk();
                } else {
                    binding.basketcodeEdt.setError(statusMessage);
                }
            } else
                warningDialog(getContext(),getString(R.string.error_in_getting_data));
        });
    }


    private void addBasketIfNotBulk(){
        String basketCode = binding.basketcodeEdt.getEditText().getText().toString().trim();
        String basketQty  = binding.basketQty.getEditText().getText().toString().trim();
        Basket basket = new Basket(basketCode,Integer.parseInt(basketQty));
        basketCodes.add(basketCode);
        basketList.add(basket);
        handleTableTitle();
        adapter.setBulk(isBulk);
        adapter.notifyDataSetChanged();
        updateViews();
        binding.basketcodeEdt.getEditText().setText("");
    }
    private void handleTableTitle() {
        if (basketList.isEmpty())
            binding.tableTitle.setVisibility(View.GONE);
        else
            binding.tableTitle.setVisibility(View.VISIBLE);
    }
    private void handleListeners() {
        binding.basketcodeEdt.getEditText().setOnKeyListener((view, i, keyEvent) -> {
            if (keyEvent.getAction() == KeyEvent.ACTION_DOWN
                    && keyEvent.getKeyCode() == KeyEvent.KEYCODE_ENTER)
            {
                handleBasketEditTextActionGo(binding.basketcodeEdt.getEditText().getText().toString().trim());
                return true;
            }
            return false;
        });
        binding.saveBtn.setOnClickListener(__->{
            if (!basketList.isEmpty()){
                totalBasketsQty = Integer.parseInt(binding.totalAddedQtn.getText().toString().trim());
                    minQty = (int) (totalQty * (1 - tolerance));
                    maxQty = (int) (totalQty * (1 + tolerance));

                    if (totalBasketsQty < minQty) {
                        warningDialog(getContext(), getString(R.string.please_add_all_loading_qty_to_baskets));

                    } else if (totalBasketsQty > maxQty){
                        warningDialog(getContext(), getString(R.string.qty_must_be_not_more_than_10_of_sign_off_qty));
                    } else {
                        onAddBasketsBottomSheetButtonsClicked.onAddBasketsBottomSheetButtonsClicked(basketList,isBulk,totalBasketsQty);
                        dismiss();
                    }

            } else {
                warningDialog(getContext(),getString(R.string.please_add_at_least_1_basket));
            }
        });
        binding.cancel.setOnClickListener(__->{
            if (!basketList.isEmpty()) {
                CustomChoiceDialog choiceDialog = new CustomChoiceDialog(getContext(), getContext().getString(R.string.cancel_now_will_remove_added_baskets), getContext().getString(R.string.are_you_sure_to_cancel));
                choiceDialog.setOnOkClicked((dialog) -> {
                    basketList.clear();
                    basketCodes.clear();
                    onAddBasketsBottomSheetButtonsClicked.onAddBasketsBottomSheetButtonsClicked(basketList,isBulk,0);
                    choiceDialog.dismiss();
                    dismiss();
                    barCodeReader.onPause();
                    barCodeReaderInterMec.onPause();
                });
                choiceDialog.setOnCancelClicked(choiceDialog::dismiss);
                choiceDialog.show();
            } else {
                dismiss();
                barCodeReader.onPause();
                barCodeReaderInterMec.onPause();
            }
        });
    }
    private void fillData() {
        binding.qtyToAddToBaskets.setText(String.valueOf(totalQty));
        binding.basketQty.getEditText().setText(getRemaining());
    }
    private BasketsAdapter adapter;
    private void setupBasketsRecyclerview() {
        adapter = new BasketsAdapter(basketList,this,isBulk);
        binding.basketcodeRv.setAdapter(adapter);
        LinearLayoutManager manager = new LinearLayoutManager(getContext()){
            @Override
            public boolean canScrollVertically() {
                return false;
            }
        };
        binding.basketcodeRv.setLayoutManager(manager);
    }
    private String getRemaining() {
        int remaining = totalQty - calculateTotalAddedQty(basketList);
        return String.valueOf(remaining);
    }

    private int calculateTotalAddedQty(List<Basket>list) {
        int total = 0;
        if (!list.isEmpty()) {
            for (Basket basketcodelst : list) {
                total += basketcodelst.getQty();
            }
        }
        return total;
    }

    private void setUnBulkViews() {
        binding.basketQty.getEditText().setEnabled(true);
        binding.basketQty.getEditText().setClickable(true);
        binding.basketQtyTxt.setVisibility(View.VISIBLE);
        binding.totalqtnTxt.setText(getContext().getString(R.string.total_added_qty));
        binding.basketQty.getEditText().requestFocus();
        updateViews();
    }
    private void updateViews() {
        binding.basketQty.getEditText().setText(getRemaining());
        binding.totalAddedQtn.setText(String.valueOf(calculateTotalAddedQty(basketList)));
    }

    @Override
    public void onBasketRemoved(int position) {
        basketList.remove(position);
        basketCodes.remove(position);
        adapter.notifyDataSetChanged();
        handleTableTitle();
        binding.basketQty.getEditText().setText(getRemaining());
        binding.totalAddedQtn.setText(calculateTotalAddedQty(basketList)+"");

    }

    @Override
    public void onBarcodeEvent(BarcodeReadEvent barcodeReadEvent) {
        getActivity().runOnUiThread(()->{
            String scannedText = barcodeReadEvent.getBarcodeData().trim();
            binding.basketcodeEdt.getEditText().setText(scannedText);
            handleBasketEditTextActionGo(scannedText);
        });
    }

    @Override
    public void onFailureEvent(BarcodeFailureEvent barcodeFailureEvent) {

    }

    @Override
    public void onTriggerEvent(TriggerStateChangeEvent triggerStateChangeEvent) {
        barCodeReader.onTrigger(triggerStateChangeEvent);
    }

    @Override
    public void barcodeRead(com.intermec.aidc.BarcodeReadEvent barcodeReadEvent) {
        getActivity().runOnUiThread(()->{
            String scannedText = barcodeReadEvent.getBarcodeData().trim();
            binding.basketcodeEdt.getEditText().setText(scannedText);
            handleBasketEditTextActionGo(scannedText);
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        barCodeReader.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        barCodeReader.onPause();
        barCodeReaderInterMec.onPause();
    }

    public interface OnAddBasketsBottomSheetButtonsClicked{
        void onAddBasketsBottomSheetButtonsClicked(List<Basket> baskets,boolean isBulk,int qty);
        void onSheetDismissed();
    }
}

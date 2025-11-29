package com.example.gbsbadrsf.MyMethods;

import android.util.Log;

import com.example.gbsbadrsf.MainActivity;
import com.honeywell.aidc.BarcodeReadEvent;
import com.honeywell.aidc.BarcodeReader;
import com.honeywell.aidc.ScannerNotClaimedException;
import com.honeywell.aidc.ScannerUnavailableException;
import com.honeywell.aidc.TriggerStateChangeEvent;
import com.honeywell.aidc.UnsupportedPropertyException;

import java.util.HashMap;
import java.util.Map;

public class SetUpBarCodeReader {
    private BarcodeReader barcodeReader;
    private BarcodeReader.BarcodeListener barcodeListener;
    private BarcodeReader.TriggerListener triggerListener;
    public static SetUpBarCodeReader barCodeReader;
    public static SetUpBarCodeReader getInstance(BarcodeReader.BarcodeListener barcodeListener,BarcodeReader.TriggerListener triggerListener){
        if (barCodeReader==null){
            barCodeReader = new SetUpBarCodeReader(barcodeListener,triggerListener);
        }
        return barCodeReader;
    }
    public SetUpBarCodeReader(BarcodeReader.BarcodeListener barcodeListener,BarcodeReader.TriggerListener triggerListener) {
        barcodeReader = MainActivity.getBarcodeObject();
        this.barcodeListener = barcodeListener;
        this.triggerListener = triggerListener;
        installBarcodeReader();
    }

    private void installBarcodeReader() {
        if (barcodeReader != null) {

            // register bar code event listener
           // barcodeReader.addBarcodeListener(barcodeListener);

            // set the trigger mode to client control
            try {
                barcodeReader.setProperty(BarcodeReader.PROPERTY_TRIGGER_CONTROL_MODE,
                        BarcodeReader.TRIGGER_CONTROL_MODE_CLIENT_CONTROL);
            } catch (UnsupportedPropertyException e) {
            }
            // register trigger state change listener


            Map<String, Object> properties = new HashMap<String, Object>();
            // Set Symbologies On/Off
            properties.put(BarcodeReader.PROPERTY_CODE_128_ENABLED, true);
            properties.put(BarcodeReader.PROPERTY_GS1_128_ENABLED, true);
            properties.put(BarcodeReader.PROPERTY_QR_CODE_ENABLED, true);
            properties.put(BarcodeReader.PROPERTY_CODE_39_ENABLED, true);
            properties.put(BarcodeReader.PROPERTY_DATAMATRIX_ENABLED, true);
            properties.put(BarcodeReader.PROPERTY_UPC_A_ENABLE, true);
            properties.put(BarcodeReader.PROPERTY_EAN_13_ENABLED, true);
            properties.put(BarcodeReader.PROPERTY_AZTEC_ENABLED, true);
            properties.put(BarcodeReader.PROPERTY_CODABAR_ENABLED, true);
            properties.put(BarcodeReader.PROPERTY_INTERLEAVED_25_ENABLED, true);
            properties.put(BarcodeReader.PROPERTY_PDF_417_ENABLED, true);
            // Set Max Code 39 barcode length
            properties.put(BarcodeReader.PROPERTY_CODE_39_MAXIMUM_LENGTH, 30);
            // Turn on center decoding
            properties.put(BarcodeReader.PROPERTY_CENTER_DECODE, true);
            // Disable bad read response, handle in onFailureEvent
            properties.put(BarcodeReader.PROPERTY_NOTIFICATION_BAD_READ_ENABLED, true);
            // Apply the settings
            properties.put(BarcodeReader.PROPERTY_EAN_13_CHECK_DIGIT_TRANSMIT_ENABLED, true);
            barcodeReader.setProperties(properties);
        }

    }
    public void onTrigger (TriggerStateChangeEvent triggerStateChangeEvent){
        try {
            // only handle trigger presses
            // turn on/off aimer, illumination and decoding
            barcodeReader.aim(triggerStateChangeEvent.getState());
            barcodeReader.light(triggerStateChangeEvent.getState());
            barcodeReader.decode(triggerStateChangeEvent.getState());

        } catch (ScannerNotClaimedException e) {
            e.printStackTrace();
        } catch (ScannerUnavailableException e) {
            e.printStackTrace();
        }
    }

    public void onResume(){
        if (barcodeReader != null) {
            try {
                barcodeReader.claim();
                barcodeReader.addBarcodeListener(barcodeListener);
                barcodeReader.addTriggerListener(triggerListener);
            } catch (ScannerUnavailableException e) {
                e.printStackTrace();
                Log.d("barcode reader error",e.getMessage());
            }
        }
    }

    public void onPause(){
        if (barcodeReader != null) {
            // release the scanner claim so we don't get any scanner
            // notifications while paused.
            barcodeReader.release();
            barcodeReader.removeBarcodeListener(barcodeListener);
            barcodeReader.removeTriggerListener(triggerListener);
//            barcodeReader.close();
        }
    }
    public String scannedData(BarcodeReadEvent barcodeReadEvent){
        return String.valueOf(barcodeReadEvent.getBarcodeData()).trim();
    }
}

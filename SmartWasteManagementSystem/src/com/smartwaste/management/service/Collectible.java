package com.smartwaste.management.service;

import com.smartwaste.management.exception.BinOverflowException;
import com.smartwaste.management.exception.InvalidWasteTypeException;

public interface Collectible {
    void collectBin(String binId) throws BinOverflowException, InvalidWasteTypeException;
    void submitFeedback(String message);
    void submitMaintenanceRequest(String message);
}

package com.example.safeherai.ui.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.safeherai.data.model.ProtectedImage;
import com.example.safeherai.data.model.VerifyResult;
import com.example.safeherai.data.repository.ImageRepository;

import java.io.File;
import java.util.List;

public class ProtectionViewModel extends AndroidViewModel {
    private final ImageRepository repository;

    public ProtectionViewModel(@NonNull Application application) {
        super(application);
        repository = new ImageRepository(application);
    }

    private final MutableLiveData<List<ProtectedImage>> _imageList = new MutableLiveData<>();
    public LiveData<List<ProtectedImage>> imageList = _imageList;

    private final MutableLiveData<ProtectedImage> _currentProtectedImage = new MutableLiveData<>();
    public LiveData<ProtectedImage> currentProtectedImage = _currentProtectedImage;

    private final MutableLiveData<VerifyResult> _verifyResult = new MutableLiveData<>();
    public LiveData<VerifyResult> verifyResult = _verifyResult;

    private final MutableLiveData<Boolean> _isLoading = new MutableLiveData<>(false);
    public LiveData<Boolean> isLoading = _isLoading;

    private final MutableLiveData<String> _errorMessage = new MutableLiveData<>();
    public LiveData<String> errorMessage = _errorMessage;

    public void protectImage(File file, boolean invisibleWatermark, boolean ownershipFingerprint,
                             boolean removeMetadata, String protectionStrength) {
        _isLoading.setValue(true);
        repository.protectImage(file, invisibleWatermark, ownershipFingerprint, removeMetadata, protectionStrength,
                new ImageRepository.RepositoryCallback<ProtectedImage>() {
                    @Override
                    public void onSuccess(ProtectedImage result) {
                        _isLoading.setValue(false);
                        _currentProtectedImage.setValue(result);
                    }

                    @Override
                    public void onError(String error) {
                        _isLoading.setValue(false);
                        _errorMessage.setValue(error);
                    }
                });
    }

    public void fetchImages() {
        _isLoading.setValue(true);
        repository.listImages(new ImageRepository.RepositoryCallback<List<ProtectedImage>>() {
            @Override
            public void onSuccess(List<ProtectedImage> result) {
                _isLoading.setValue(false);
                _imageList.setValue(result);
            }

            @Override
            public void onError(String error) {
                _isLoading.setValue(false);
                _errorMessage.setValue(error);
            }
        });
    }

    public void fetchImageDetails(String protectionId) {
        _isLoading.setValue(true);
        repository.getImageDetails(protectionId, new ImageRepository.RepositoryCallback<ProtectedImage>() {
            @Override
            public void onSuccess(ProtectedImage result) {
                _isLoading.setValue(false);
                _currentProtectedImage.setValue(result);
            }

            @Override
            public void onError(String error) {
                _isLoading.setValue(false);
                _errorMessage.setValue(error);
            }
        });
    }

    public void verifyImage(String protectionId) {
        _isLoading.setValue(true);
        repository.verifyImage(protectionId, new ImageRepository.RepositoryCallback<VerifyResult>() {
            @Override
            public void onSuccess(VerifyResult result) {
                _isLoading.setValue(false);
                _verifyResult.setValue(result);
            }

            @Override
            public void onError(String error) {
                _isLoading.setValue(false);
                _errorMessage.setValue(error);
            }
        });
    }

    public void deleteImage(String protectionId) {
        _isLoading.setValue(true);
        repository.deleteImage(protectionId, new ImageRepository.RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                _isLoading.setValue(false);
                fetchImages();
            }

            @Override
            public void onError(String error) {
                _isLoading.setValue(false);
                _errorMessage.setValue(error);
            }
        });
    }
}

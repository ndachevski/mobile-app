package com.foodis.recipies.utils;

import android.view.View;

import com.foodis.recipies.databinding.ViewStateBinding;

public class StateRenderer {   // drives the loading error offline empty overlay view_state.xml and hides it on success to reveal the real content behind it without this every fragment would re-implement the same five visibility tweaks and inevitably forget at least one with it each fragment render is just a five line switch it also holds two refs the state overlay binding and the actual content view

    private final ViewStateBinding state;
    private final View content;

    public StateRenderer(ViewStateBinding state, View content) {
        this.state = state;
        this.content = content;
    }

    public void setRetryListener(View.OnClickListener listener) {
        state.retryButton.setOnClickListener(listener);
    }// retry button shown in error and offline states

    public void setSettingsListener(View.OnClickListener listener) {
        state.settingsButton.setOnClickListener(listener);
    }// open settings button shown only in offline state

    public void showLoading() {   // loading show spinner and hide everything else
        state.getRoot().setVisibility(View.VISIBLE);
        state.progressIndicator.setVisibility(View.VISIBLE);
        state.stateMessage.setVisibility(View.GONE);
        state.retryButton.setVisibility(View.GONE);
        state.settingsButton.setVisibility(View.GONE);
        content.setVisibility(View.GONE);
    }

    public void showContent() {   // success hide overlay and show real content
        state.getRoot().setVisibility(View.GONE);
        content.setVisibility(View.VISIBLE);
    }

    public void showError(String message) {   // error show message and retry button no settings button cuz error is not network specific
        state.getRoot().setVisibility(View.VISIBLE);
        state.progressIndicator.setVisibility(View.GONE);
        state.stateMessage.setVisibility(View.VISIBLE);
        state.stateMessage.setText(message);
        state.retryButton.setVisibility(View.VISIBLE);
        state.settingsButton.setVisibility(View.GONE);
        content.setVisibility(View.GONE);
    }

    public void showOffline(String message) {   // offline show message retry and settings button so user can fix their wifi
        state.getRoot().setVisibility(View.VISIBLE);
        state.progressIndicator.setVisibility(View.GONE);
        state.stateMessage.setVisibility(View.VISIBLE);
        state.stateMessage.setText(message);
        state.retryButton.setVisibility(View.VISIBLE);
        state.settingsButton.setVisibility(View.VISIBLE);
        content.setVisibility(View.GONE);
    }

    public void showEmpty(String message) {   // empty show message only no retry cuz the server responded fine it just had no results
        state.getRoot().setVisibility(View.VISIBLE);
        state.progressIndicator.setVisibility(View.GONE);
        state.stateMessage.setVisibility(View.VISIBLE);
        state.stateMessage.setText(message);
        state.retryButton.setVisibility(View.GONE);
        state.settingsButton.setVisibility(View.GONE);
        content.setVisibility(View.GONE);
    }
}

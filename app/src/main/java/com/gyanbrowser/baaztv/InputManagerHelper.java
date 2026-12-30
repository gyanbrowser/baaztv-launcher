package com.gyanbrowser.baaztv;

import android.content.Context;
import android.content.Intent;
import android.media.tv.TvContract;
import android.media.tv.TvInputInfo;
import android.media.tv.TvInputManager;
import android.net.Uri;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Queries hardware/passthrough TV inputs via TvInputManager with safe fallbacks.
 */
public final class InputManagerHelper {

    public static final class InputItem {
        public final String id;
        public final String displayName;
        public final String statusText;
        public final boolean isHardware;

        public InputItem(String id, String displayName, String statusText, boolean isHardware) {
            this.id = id;
            this.displayName = displayName;
            this.statusText = statusText;
            this.isHardware = isHardware;
        }
    }

    private InputManagerHelper() {}

    public static List<InputItem> getVisibleInputs(Context context, PrefsManager prefs) {
        List<InputItem> list = new ArrayList<>();
        Set<String> hidden = prefs.getHiddenInputs();
        TvInputManager tim = (TvInputManager) context.getSystemService(Context.TV_INPUT_SERVICE);
        if (tim == null) {
            return list;
        }
        try {
            List<TvInputInfo> infos = tim.getTvInputList();
            if (infos == null) {
                return list;
            }
            for (TvInputInfo info : infos) {
                String id = info.getId();
                if (hidden.contains(id)) {
                    continue;
                }
                CharSequence labelCs = info.loadLabel(context);
                String defaultName = labelCs != null ? labelCs.toString() : id;
                String displayName = prefs.getCustomInputName(id, defaultName);

                int state = TvInputManager.INPUT_STATE_CONNECTED;
                try {
                    state = tim.getInputState(id);
                } catch (Exception ignored) {
                }
                String status;
                if (state == TvInputManager.INPUT_STATE_CONNECTED) {
                    status = "Ready";
                } else if (state == TvInputManager.INPUT_STATE_CONNECTED_STANDBY) {
                    status = "Standby";
                } else {
                    status = "Disconnected";
                }
                list.add(new InputItem(id, displayName, status, info.isPassthroughInput()));
            }
        } catch (Exception ignored) {
        }
        return list;
    }

    public static boolean switchToInput(Context context, InputItem item, PrefsManager prefs) {
        prefs.setActiveInputLabel(item.displayName + " • " + item.statusText);
        try {
            Uri uri = TvContract.buildChannelUriForPassthroughInput(item.id);
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}

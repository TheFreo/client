package ru.curoviyxru.phoenix.ui.contents;

import java.util.Hashtable;
import ru.curoviyxru.j2vk.api.requests.wall.WallAdd;
import ru.curoviyxru.j2vk.api.responses.wall.WallPostResponse;
import ru.curoviyxru.phoenix.Localization;
import ru.curoviyxru.phoenix.ui.AppCanvas;
import ru.curoviyxru.phoenix.ui.Field;
import ru.curoviyxru.phoenix.ui.PopupButton;
import ru.curoviyxru.phoenix.ui.PopupMenu;

/**
 *
 * @author Freo
 */
public class WallPostWindow {
    private static final Hashtable drafts = new Hashtable();
    private static boolean sending;

    public static void show(final long ownerId, final ScrollContent wall) {
        final Long key = new Long(ownerId);
        final PopupMenu menu = new PopupMenu();
        menu.setTitle(Localization.get("action.writePost"));
        final Field text = new Field(Localization.get("element.postText"), (String) drafts.get(key));
        menu.add(text);
        menu.add(new PopupButton(Localization.get("action.publish")) {
            public void actionPerformed() {
                final String message = text.getText();
                if (sending || message == null || message.trim().length() == 0) {
                    return;
                }
                sending = true;
                drafts.put(key, message);
                AppCanvas.instance.closePopup();
                send(key, message, wall);
            }
        }.setIcon("new/send.rle"));
        menu.add(new PopupButton(Localization.get("action.cancel")) {
            public void actionPerformed() {
                if (text.getText() == null) {
                    drafts.remove(key);
                } else {
                    drafts.put(key, text.getText());
                }
                AppCanvas.instance.closePopup();
            }
        });
        AppCanvas.instance.showPopup(menu);
    }

    private static void send(final Long key, final String message, final ScrollContent wall) {
        new Thread() {
            public void run() {
                AppCanvas.instance.setProgress(true);
                try {
                    WallPostResponse r = (WallPostResponse) new WallAdd(key.longValue(), message).execute();
                    if (r != null && r.isSuccessful()) {
                        drafts.remove(key);
                        wall.refresh();
                    } else {
                        String reason = r == null || r.error_msg == null ? "" : r.error_msg;
                        AppCanvas.instance.dropError(Localization.get("error.postFailed") + " " + reason);
                    }
                } catch (Exception e) {
                    AppCanvas.instance.dropError(e);
                }
                sending = false;
                AppCanvas.instance.setProgress(false);
            }
        }.start();
    }
}

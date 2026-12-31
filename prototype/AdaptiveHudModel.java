package com.tj.spidermandroid;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * Project QUEENS adaptive HUD state model.
 *
 * This class deliberately does not guess game state from timers or screen pixels.
 * The launcher/runtime must call setContext() only when it has a verified signal.
 * Until then, MANUAL exposes the complete configured control set.
 */
final class AdaptiveHudModel {
    enum Context {
        MANUAL, FREE_ROAM, SWINGING, GROUND_COMBAT, AIR_COMBAT,
        WALL_CRAWLING, STEALTH, FALLING, MENU
    }

    enum Action {
        MOVE, CAMERA, JUMP, DODGE, ATTACK, INTERACT,
        WEB_SHOT, WEB_SWING, WEB_ZIP, DIVE, RELEASE,
        SECONDARY, GADGET, FINISHER, AIR_ATTACK,
        WALL_CLIMB, DROP, PERCH, TAKEDOWN,
        MENU_SELECT, BACK
    }

    interface Listener {
        void onHudStateChanged(Context context, Set<Action> visibleActions);
    }

    private static final EnumSet<Action> ALL = EnumSet.allOf(Action.class);
    private static final EnumSet<Action> FREE_ROAM = set(
        Action.MOVE, Action.CAMERA, Action.JUMP, Action.DODGE,
        Action.WEB_SHOT, Action.WEB_SWING, Action.WEB_ZIP,
        Action.INTERACT, Action.SECONDARY, Action.GADGET
    );
    private static final EnumSet<Action> SWINGING = set(
        Action.MOVE, Action.CAMERA, Action.WEB_SWING, Action.WEB_ZIP,
        Action.DIVE, Action.RELEASE, Action.WEB_SHOT
    );
    private static final EnumSet<Action> GROUND_COMBAT = set(
        Action.MOVE, Action.CAMERA, Action.JUMP, Action.DODGE,
        Action.ATTACK, Action.WEB_SHOT, Action.SECONDARY,
        Action.GADGET, Action.FINISHER, Action.INTERACT
    );
    private static final EnumSet<Action> AIR_COMBAT = set(
        Action.MOVE, Action.CAMERA, Action.DODGE, Action.AIR_ATTACK,
        Action.WEB_SHOT, Action.WEB_ZIP, Action.SECONDARY, Action.FINISHER
    );
    private static final EnumSet<Action> WALL_CRAWLING = set(
        Action.MOVE, Action.CAMERA, Action.WALL_CLIMB, Action.DROP,
        Action.INTERACT, Action.WEB_SHOT
    );
    private static final EnumSet<Action> STEALTH = set(
        Action.MOVE, Action.CAMERA, Action.PERCH, Action.TAKEDOWN,
        Action.WEB_SHOT, Action.WEB_ZIP, Action.INTERACT
    );
    private static final EnumSet<Action> FALLING = set(
        Action.MOVE, Action.CAMERA, Action.WEB_SWING,
        Action.WEB_ZIP, Action.DIVE, Action.RELEASE
    );
    private static final EnumSet<Action> MENU = set(
        Action.MOVE, Action.CAMERA, Action.MENU_SELECT, Action.BACK
    );

    private Context context = Context.MANUAL;
    private boolean manualOverride;
    private Listener listener;

    AdaptiveHudModel(Listener listener) {
        this.listener = listener;
        publish();
    }

    void setListener(Listener listener) {
        this.listener = listener;
        publish();
    }

    /** Call only from a verified runtime/game-state signal. */
    void setContext(Context next) {
        if (next == null || manualOverride || context == next) return;
        context = next;
        publish();
    }

    /** User-selected manual layout mode; true disables automatic context changes. */
    void setManualOverride(boolean enabled) {
        if (manualOverride == enabled) return;
        manualOverride = enabled;
        if (enabled) context = Context.MANUAL;
        publish();
    }

    Context getContext() {
        return context;
    }

    boolean isManualOverride() {
        return manualOverride;
    }

    Set<Action> getVisibleActions() {
        EnumSet<Action> actions;
        switch (context) {
            case FREE_ROAM: actions = FREE_ROAM.clone(); break;
            case SWINGING: actions = SWINGING.clone(); break;
            case GROUND_COMBAT: actions = GROUND_COMBAT.clone(); break;
            case AIR_COMBAT: actions = AIR_COMBAT.clone(); break;
            case WALL_CRAWLING: actions = WALL_CRAWLING.clone(); break;
            case STEALTH: actions = STEALTH.clone(); break;
            case FALLING: actions = FALLING.clone(); break;
            case MENU: actions = MENU.clone(); break;
            case MANUAL:
            default: actions = ALL.clone(); break;
        }
        return Collections.unmodifiableSet(actions);
    }

    private void publish() {
        if (listener != null) listener.onHudStateChanged(context, getVisibleActions());
    }

    private static EnumSet<Action> set(Action first, Action... rest) {
        return EnumSet.of(first, rest);
    }
}

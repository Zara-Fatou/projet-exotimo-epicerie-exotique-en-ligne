package com.exotimo.app.gestes;

import android.content.Context;
import android.view.GestureDetector;
import android.view.MotionEvent;

/**
 * Gère les gestes de l'utilisateur (tap simple, double-tap, swipe gauche et droite).
 */
public class GestionnaireGestes {

    public interface Callback {
        default void onTapSimple() {
        }

        default void onDoubleTap() {
        }

        default void onSwipeGauche() {
        }

        default void onSwipeDroite() {
        }
    }

    private static final int DISTANCE_SWIPE_MIN = 100;
    private static final int VITESSE_SWIPE_MIN = 100;

    private final GestureDetector detecteur;

    public GestionnaireGestes(Context contexte, Callback callback) {
        detecteur = new GestureDetector(contexte, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onSingleTapConfirmed(MotionEvent e) {
                callback.onTapSimple();
                return true;
            }

            @Override
            public boolean onDoubleTap(MotionEvent e) {
                callback.onDoubleTap();
                return true;
            }

            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float vitesseX, float vitesseY) {
                if (e1 == null) {
                    return false;
                }

                float distanceX = e2.getX() - e1.getX();
                float distanceY = e2.getY() - e1.getY();

                boolean estHorizontal = Math.abs(distanceX) > Math.abs(distanceY);
                boolean estAssezLoin = Math.abs(distanceX) > DISTANCE_SWIPE_MIN;
                boolean estAssezRapide = Math.abs(vitesseX) > VITESSE_SWIPE_MIN;

                if (estHorizontal && estAssezLoin && estAssezRapide) {
                    if (distanceX > 0) {
                        callback.onSwipeDroite();
                    } else {
                        callback.onSwipeGauche();
                    }
                    return true;
                }
                return false;
            }
        });
    }

    public boolean onTouchEvent(MotionEvent event) {
        return detecteur.onTouchEvent(event);
    }
}

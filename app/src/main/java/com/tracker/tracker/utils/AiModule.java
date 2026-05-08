package com.tracker.tracker.utils;

import java.util.Calendar;

public class AiModule {

    public static String getAdvice(int progressPercentage, boolean isRaining, boolean isSport) {
        String baseAdvice = "";
        
        Calendar rightNow = Calendar.getInstance();
        int hour = rightNow.get(Calendar.HOUR_OF_DAY);

        if (progressPercentage == 0) {
            if (hour < 10) {
                baseAdvice = "C'est le matin, le moment idéal pour accomplir vos habitudes prioritaires !";
            } else if (hour > 20) {
                baseAdvice = "La journée est presque finie, essayez d'en faire au moins une petite avant de dormir.";
            } else {
                baseAdvice = "Commencez par une seule habitude facile pour aujourd'hui.";
            }
        } else if (progressPercentage < 50) {
            if (hour > 18) {
                baseAdvice = "Il se fait tard, mais il reste du temps pour améliorer votre score !";
            } else {
                baseAdvice = "Essayez de réduire vos objectifs pour les rendre plus faciles.";
            }
        } else if (progressPercentage <= 80) {
            baseAdvice = "Bonne progression. Continuez vos efforts.";
        } else {
            if (hour < 12) {
                baseAdvice = "Incroyable ! Vous avez presque tout fini avant midi !";
            } else {
                baseAdvice = "Excellent travail. Vous pouvez augmenter légèrement vos objectifs.";
            }
        }

        if (isRaining && isSport) {
            return baseAdvice + "\n\nAstuce Météo : Il pleut ! Pourquoi ne pas faire une activité sportive à la maison ?";
        }

        return baseAdvice;
    }
}

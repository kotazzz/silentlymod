package dev.silently.query;

import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;

public final class SignTexts {
    private SignTexts() {
    }

    public static boolean hasText(SignBlockEntity sign) {
        return sideHasText(sign, true) || sideHasText(sign, false);
    }

    public static boolean replaceRandom(SignBlockEntity sign, RandomSource random) {
        if (sideHasText(sign, true)) {
            replaceOnSide(sign, random, true);
            return true;
        }
        if (sideHasText(sign, false)) {
            replaceOnSide(sign, random, false);
            return true;
        }
        return false;
    }

    private static boolean sideHasText(SignBlockEntity sign, boolean front) {
        SignText text = sign.getText(front);
        for (int line = 0; line < SignText.LINES; line++) {
            String value = text.getMessage(line, false).getString();
            if (value.codePointCount(0, value.length()) > 0) {
                return true;
            }
        }
        return false;
    }

    private static void replaceOnSide(SignBlockEntity sign, RandomSource random, boolean front) {
        SignText text = sign.getText(front);
        int foundLine = 0;
        int foundIndex = 0;
        int seen = 0;
        for (int line = 0; line < SignText.LINES; line++) {
            String value = text.getMessage(line, false).getString();
            int count = value.codePointCount(0, value.length());
            for (int index = 0; index < count; index++) {
                seen++;
                if (random.nextInt(seen) == 0) {
                    foundLine = line;
                    foundIndex = index;
                }
            }
        }
        int line = foundLine;
        int index = foundIndex;
        sign.updateText(current -> replaceCodePoint(current, line, index), front);
    }

    private static SignText replaceCodePoint(SignText text, int line, int codePointIndex) {
        Component original = text.getMessage(line, false);
        String value = original.getString();
        int start = value.offsetByCodePoints(0, codePointIndex);
        int end = value.offsetByCodePoints(0, codePointIndex + 1);
        String updated = value.substring(0, start) + "?" + value.substring(end);
        return text.setMessage(line, Component.literal(updated).withStyle(original.getStyle()));
    }
}

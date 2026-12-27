package dev.silently.paper.query;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.block.Sign;
import org.bukkit.block.sign.Side;

import java.util.Random;

public final class SignTexts {
    private static final PlainTextComponentSerializer PLAIN = PlainTextComponentSerializer.plainText();

    private SignTexts() {
    }

    public static boolean hasText(Sign sign, Side side) {
        for (Component line : sign.getSide(side).lines()) {
            if (!PLAIN.serialize(line).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    public static boolean replaceRandomNonSpace(Sign sign, Side side, Random random) {
        int foundLine = -1;
        int foundIndex = -1;
        int seen = 0;
        for (int line = 0; line < 4; line++) {
            String value = PLAIN.serialize(sign.getSide(side).line(line));
            int count = value.codePointCount(0, value.length());
            for (int index = 0; index < count; index++) {
                int codePoint = value.codePointAt(value.offsetByCodePoints(0, index));
                if (Character.isWhitespace(codePoint)) {
                    continue;
                }
                seen++;
                if (random.nextInt(seen) == 0) {
                    foundLine = line;
                    foundIndex = index;
                }
            }
        }
        if (foundLine < 0) {
            return false;
        }
        Component original = sign.getSide(side).line(foundLine);
        String value = PLAIN.serialize(original);
        int start = value.offsetByCodePoints(0, foundIndex);
        int end = value.offsetByCodePoints(0, foundIndex + 1);
        String updated = value.substring(0, start) + "?" + value.substring(end);
        Style style = original.style();
        sign.getSide(side).line(foundLine, Component.text(updated, style));
        sign.update(true, false);
        return true;
    }
}
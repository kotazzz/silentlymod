package dev.silently.query;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.WritableBookContent;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.block.entity.LecternBlockEntity;

import java.lang.reflect.Method;

public final class LecternPages {
    private static final Method SET_PAGE;

    static {
        Method method = null;
        try {
            method = LecternBlockEntity.class.getDeclaredMethod("setPage", int.class);
            method.setAccessible(true);
        } catch (ReflectiveOperationException ignored) {
        }
        SET_PAGE = method;
    }

    private LecternPages() {
    }

    public static int pageCount(ItemStack book) {
        WrittenBookContent written = book.get(DataComponents.WRITTEN_BOOK_CONTENT);
        if (written != null) {
            return written.pages().size();
        }
        WritableBookContent writable = book.get(DataComponents.WRITABLE_BOOK_CONTENT);
        if (writable != null) {
            return writable.pages().size();
        }
        return 0;
    }

    public static boolean canAdvance(LecternBlockEntity lectern) {
        if (!lectern.hasBook()) {
            return false;
        }
        int pages = pageCount(lectern.getBook());
        return pages > 1 && lectern.getPage() < pages - 1;
    }

    public static boolean advance(LecternBlockEntity lectern) {
        if (!canAdvance(lectern) || SET_PAGE == null) {
            return false;
        }
        try {
            SET_PAGE.invoke(lectern, lectern.getPage() + 1);
            lectern.setChanged();
            return true;
        } catch (ReflectiveOperationException exception) {
            return false;
        }
    }
}

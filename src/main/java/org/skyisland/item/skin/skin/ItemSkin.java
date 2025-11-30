package org.skyisland.item.skin.skin;

import org.jetbrains.annotations.NotNull;

public record ItemSkin(
        @NotNull
        String namespace,
        @NotNull
        String key,
        @NotNull
        String customModel
) implements SkinIdentifier {

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj instanceof SkinIdentifier skinIdentifier) {
            return SkinIdentifier.DEFAULT_COMPARATOR.compare(this, skinIdentifier) == 0;
        }
        return false;
    }

}

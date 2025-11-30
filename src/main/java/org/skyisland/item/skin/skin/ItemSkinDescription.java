package org.skyisland.item.skin.skin;

import lombok.Builder;
import org.jetbrains.annotations.NotNull;

@Builder
public record ItemSkinDescription(
        @NotNull
        String namespace,
        @NotNull
        String key,
        @NotNull
        String customModel,
        @NotNull
        String translateName,
        boolean colored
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

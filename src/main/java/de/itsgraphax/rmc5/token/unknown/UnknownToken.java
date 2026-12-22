package de.itsgraphax.rmc5.token.unknown;

import de.itsgraphax.rmc5.token.Token;
import de.itsgraphax.rmc5.token.TokenIdentifier;
import de.itsgraphax.rmc5.token.TokenRarity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class UnknownToken extends Token {
    public UnknownToken() {
        super(TokenIdentifier.UNKNOWN, TokenRarity.RARE);
    }

    @Override
    public @NotNull String getSprite(Player p, int slot) {
        return "items:rmc5/misc/unknown";
    }
}

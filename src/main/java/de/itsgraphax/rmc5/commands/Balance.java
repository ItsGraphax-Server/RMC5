package de.itsgraphax.rmc5.commands;

import de.itsgraphax.rmc5.misc.Utils;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.paper.Executor;
import org.bukkit.entity.Player;

import static de.itsgraphax.rmc5.RmcPlugin.rmc;

@Command("balance")
@Aliases("bal")
public class Balance {
    @Executes
    void balance(@Executor Player p) {
        int bal = rmc.pdc.getCredits(p);
        p.sendMessage(Utils.sourcePrefix("misc/credit", "",
                rmc.rt.translatable("command.balance.balance", String.valueOf(bal))));
    }
}

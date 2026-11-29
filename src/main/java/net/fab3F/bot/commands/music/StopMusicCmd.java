package net.fab3F.bot.commands.music;

import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.fab3F.bot.commandTypes.ServerMusicCommand;
import net.fab3F.bot.music.MusicHandler;
import net.fab3F.bot.music.VoiceHelper;
import net.fab3F.bot.perm.PermissionGroup;
import org.jspecify.annotations.NonNull;

public class StopMusicCmd extends ServerMusicCommand {
    public StopMusicCmd(MusicHandler musicHandler) {
        super(musicHandler);
    }

    @Override
    public boolean performServerCommand(@NonNull SlashCommandInteractionEvent e, @NonNull OptionContext optionContext, @NonNull Guild guild, @NonNull Member member) {
        // Check for same voice channel
        if (!VoiceHelper.joinHelper(member, guild.getSelfMember(), e.getJDA(), false)) {
            return false;
        }

        if (this.musicHandler.stopGuild(guild)) {
            e.reply("Wiedergabe gestoppt und Wiedergabeliste geleert.").queue();
            return true;
        }
        return false;
    }

    @Override
    public @NonNull PermissionGroup getUserPermission() {
        return PermissionGroup.VOICE_NORMAL;
    }

    @Override
    public String getFurtherUsage() {
        return "Um diesen Befehl auszuführen, musst du dich im selben Sprachkanal wie der Bot befinden.";
    }

    @Override
    public @NonNull String getDescription() {
        return "Stoppt die Musik und löscht die Wiedergabeliste";
    }
}

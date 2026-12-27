/*
 * Holloway Engine
 * Copyright (C) 2026 Ilúvatar
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package age.of.civilizations2.jakowski.lukasz;

import com.codedisaster.steamworks.*;

class Steam_Game {
    protected SteamUser user;
    protected SteamUserStats userStats;
    protected SteamRemoteStorage remoteStorage;
    protected SteamUGC ugc;
    protected SteamUtils utils;
    protected SteamApps apps;
    protected SteamFriends friends;
    protected int S_VASS;
    protected int S_UNIO;
    protected int S_ALLI;
    protected static int iScore;
    protected SteamLeaderboardHandle currentLeaderboard;

    protected Steam_Game() {}
    protected final void uploadVassals() {}
    protected final void uploadUnions() {}
    protected final void uploadAlliance() {}
    protected final void uploadScore() {}
    protected final void checkGovermentAchievement(int i) {}
    protected final void checkFormableAchievement(int i) {}
    protected final void uploadScore_OnSave() {}
    protected final void checkAchievement() {}
}

/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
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
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.web;

import com.badlogic.gdx.Files;
import com.github.xpenatan.gdx.teavm.backends.web.WebApplication;
import com.github.xpenatan.gdx.teavm.backends.web.WebApplicationConfiguration;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.watabou.noosa.Game;
import com.watabou.utils.FileUtils;
import com.watabou.utils.Reflection;

//Entry point for the browser (TeaVM) build of the game
public class WebLauncher {

	public static void main( String[] args ) {

		Game.version = WebBuildInfo.VERSION_NAME;
		Game.versionCode = WebBuildInfo.VERSION_CODE;

		//TeaVM can't look up arbitrary classes by name, so we use a build-time generated registry
		Reflection.setProvider( WebReflectionProvider.create() );

		Thread.setDefaultUncaughtExceptionHandler( new Thread.UncaughtExceptionHandler() {
			@Override
			public void uncaughtException( Thread thread, Throwable throwable ) {
				Game.reportException( throwable );
			}
		});

		//saves live in the browser's IndexedDB, via libGDX local files
		FileUtils.setDefaultFileProperties( Files.FileType.Local, "" );

		WebApplicationConfiguration config = new WebApplicationConfiguration();
		//fill the browser window
		config.width = 0;
		config.height = 0;
		//render at full device resolution, so pixel art stays crisp and UI scaling matches the screen
		config.usePhysicalPixels = true;
		config.antialiasing = false;
		config.storagePrefix = "dungeonpixel_";
		config.localStoragePrefix = "dungeonpixel/saves";
		config.preloadListener = assetLoader -> assetLoader.loadScript( "freetype.js" );

		new WebApplication( new ShatteredPixelDungeon( new WebPlatformSupport() ), config );
	}

}

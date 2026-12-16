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

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.g2d.PixmapPacker;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.watabou.utils.PlatformSupport;

import java.util.ArrayList;
import java.util.HashMap;

public class WebPlatformSupport extends PlatformSupport {

	@Override
	public void updateDisplaySize() {
		//the canvas always fills the browser window, nothing to record
	}

	@Override
	public boolean supportsFullScreen() {
		return true;
	}

	private boolean firstUpdate = true;

	@Override
	public void updateSystemUI() {
		//browsers only allow entering fullscreen in response to user input,
		// so on startup we always begin windowed and reflect that in settings
		if (firstUpdate){
			firstUpdate = false;
			if (SPDSettings.fullscreen() && !Gdx.graphics.isFullscreen()){
				SPDSettings.put( SPDSettings.KEY_FULLSCREEN, false );
			}
			return;
		}
		Gdx.app.postRunnable( new Runnable() {
			@Override
			public void run() {
				if (SPDSettings.fullscreen()){
					if (!Gdx.graphics.isFullscreen()) {
						Gdx.graphics.setFullscreenMode( Gdx.graphics.getDisplayMode() );
					}
				} else if (Gdx.graphics.isFullscreen()){
					Gdx.graphics.setWindowedMode( Gdx.graphics.getWidth(), Gdx.graphics.getHeight() );
				}
			}
		});
	}

	@Override
	public boolean connectedToUnmeteredNetwork() {
		return true;
	}

	@Override
	public boolean supportsVibration() {
		return false;
	}

	/* FONT SUPPORT */

	//custom pixel font, for use with Latin and Cyrillic languages
	private static FreeTypeFontGenerator pixelFontGenerator;
	//smooth font (droid sans), for asian and arabic fonts
	private static FreeTypeFontGenerator smoothFontGenerator;

	@Override
	public void setupFontGenerators( int pageSize, boolean systemfont ) {
		//don't bother doing anything if nothing has changed
		if (fonts != null && this.pageSize == pageSize && this.systemfont == systemfont){
			return;
		}
		this.pageSize = pageSize;
		this.systemfont = systemfont;

		resetGenerators(false);
		fonts = new HashMap<>();

		if (systemfont) {
			pixelFontGenerator = smoothFontGenerator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/droid_sans.ttf"));
		} else {
			pixelFontGenerator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/pixel_font.ttf"));
			smoothFontGenerator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/droid_sans.ttf"));
		}

		fonts.put(pixelFontGenerator, new HashMap<>());
		fonts.put(smoothFontGenerator, new HashMap<>());

		packer = new PixmapPacker(pageSize, pageSize, Pixmap.Format.RGBA8888, 1, false);
	}

	//The desktop version uses regexes with unicode block names here,
	// which TeaVM's regex implementation doesn't support. We use explicit ranges instead.

	//Hangul, CJK, Halfwidth/Fullwidth, Hiragana, Katakana, Arabic, Arabic presentation forms B
	private static boolean needsSmoothFont( char c ){
		return (c >= 0xAC00 && c <= 0xD7AF)
				|| (c >= 0x4E00 && c <= 0x9FFF)
				|| (c >= 0x3000 && c <= 0x303F)
				|| (c >= 0xFF00 && c <= 0xFFEF)
				|| (c >= 0x3040 && c <= 0x309F)
				|| (c >= 0x30A0 && c <= 0x30FF)
				|| (c >= 0x0600 && c <= 0x06FF)
				|| (c >= 0xFE70 && c <= 0xFEFF);
	}

	@Override
	protected FreeTypeFontGenerator getGeneratorForString( String input ){
		for (int i = 0; i < input.length(); i++){
			if (needsSmoothFont(input.charAt(i))){
				return smoothFontGenerator;
			}
		}
		return pixelFontGenerator;
	}

	//characters which get split on both sides:
	// newline, '_', '(', ')', Hiragana, Katakana, CJK ideographs, CJK symbols and punctuation
	private static boolean isSplitChar( char c, boolean multiline ){
		if (c == '\n' || c == '_' || c == '(' || c == ')') return true;
		if (multiline && c == ' ') return true;
		return (c >= 0x3040 && c <= 0x309F)
				|| (c >= 0x30A0 && c <= 0x30FF)
				|| (c >= 0x4E00 && c <= 0x9FFF)
				|| (c >= 0x3000 && c <= 0x303F);
	}

	//matches the desktop regex splitter behaviour:
	// split before and after each split char, and before and after each '**'
	@Override
	public String[] splitforTextBlock( String text, boolean multiline ) {
		ArrayList<String> result = new ArrayList<>();
		int len = text.length();
		int start = 0;
		for (int i = 1; i < len; i++){
			boolean boundary = isSplitChar(text.charAt(i), multiline)
					|| isSplitChar(text.charAt(i-1), multiline)
					|| (i + 1 < len && text.charAt(i) == '*' && text.charAt(i+1) == '*')
					|| (i >= 2 && text.charAt(i-1) == '*' && text.charAt(i-2) == '*');
			if (boundary){
				result.add(text.substring(start, i));
				start = i;
			}
		}
		if (start < len || len == 0){
			result.add(text.substring(start));
		}
		return result.toArray(new String[0]);
	}
}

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

package com.watabou.utils;

import com.badlogic.gdx.utils.reflect.ClassReflection;
import com.watabou.noosa.Game;

//wrapper for libGDX reflection
//Platforms without full JVM reflection (e.g. the web/TeaVM build) can install a Provider,
// which is consulted before falling back to libGDX reflection.
public class Reflection {

	public interface Factory {
		Object create();
	}

	public interface Provider {
		//each method returns null if the provider has no information about the class
		Class forName( String name );
		Object newInstance( Class cls ) throws Exception;
		Boolean isMemberClass( Class cls );
		Boolean isStatic( Class cls );
		String getName( Class cls );
		String getSimpleName( Class cls );
		Class getSuperclass( Class cls );
	}

	private static Provider provider = null;

	public static void setProvider( Provider p ){
		provider = p;
	}

	public static boolean isMemberClass( Class cls ){
		if (provider != null){
			Boolean result = provider.isMemberClass(cls);
			if (result != null) return result;
		}
		return ClassReflection.isMemberClass(cls);
	}
	
	public static boolean isStatic( Class cls ){
		if (provider != null){
			Boolean result = provider.isStatic(cls);
			if (result != null) return result;
		}
		return ClassReflection.isStaticClass(cls);
	}
	
	public static <T> T newInstance( Class<T> cls ){
		try {
			return newInstanceUnhandled(cls);
		} catch (Exception e) {
			Game.reportException(e);
			return null;
		}
	}
	
	@SuppressWarnings("unchecked")
	public static <T> T newInstanceUnhandled( Class<T> cls ) throws Exception {
		if (provider != null){
			Object result = provider.newInstance(cls);
			if (result != null) return (T) result;
		}
		return ClassReflection.newInstance(cls);
	}
	
	public static Class forName( String name ){
		try {
			return forNameUnhandled(name);
		} catch (Exception e) {
			Game.reportException(e);
			return null;
		}
	}
	
	public static Class forNameUnhandled( String name ) throws Exception {
		if (provider != null){
			Class result = provider.forName(name);
			if (result != null) return result;
		}
		return ClassReflection.forName( name );
	}

	public static String getName( Class cls ){
		if (provider != null){
			String result = provider.getName(cls);
			if (result != null) return result;
		}
		return cls.getName();
	}

	public static String getSimpleName( Class cls ){
		if (provider != null){
			String result = provider.getSimpleName(cls);
			if (result != null) return result;
		}
		return cls.getSimpleName();
	}

	public static Class getSuperclass( Class cls ){
		if (provider != null){
			Class result = provider.getSuperclass(cls);
			if (result != null) return result;
		}
		return cls.getSuperclass();
	}
	
}

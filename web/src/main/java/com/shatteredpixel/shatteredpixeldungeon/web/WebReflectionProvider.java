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

import com.watabou.utils.Reflection;

import java.util.HashMap;

//Reflection data for every game class, generated at build time (see web/src/generator).
//This replaces Class.forName / newInstance / getName, which TeaVM only partially supports.
public class WebReflectionProvider implements Reflection.Provider {

	public static final int MEMBER = 1;
	public static final int STATIC = 2;

	private static class Entry {
		String name;
		String simpleName;
		Class cls;
		Class superclass;
		int flags;
		Reflection.Factory factory;
	}

	private final HashMap<String, Entry> byName = new HashMap<>();
	private final HashMap<Class, Entry> byClass = new HashMap<>();

	public static WebReflectionProvider create(){
		WebReflectionProvider provider = new WebReflectionProvider();
		WebReflectionRegistry.registerAll(provider);
		return provider;
	}

	//called from generated code
	public void add( String name, String simpleName, Class cls, Class superclass, int flags, Reflection.Factory factory ){
		Entry e = new Entry();
		e.name = name;
		e.simpleName = simpleName;
		e.cls = cls;
		e.superclass = superclass;
		e.flags = flags;
		e.factory = factory;
		byName.put(name, e);
		byClass.put(cls, e);
	}

	@Override
	public Class forName( String name ) {
		Entry e = byName.get(name);
		return e == null ? null : e.cls;
	}

	@Override
	public Object newInstance( Class cls ) throws Exception {
		Entry e = byClass.get(cls);
		if (e == null) return null;
		if (e.factory == null){
			throw new InstantiationException("No accessible no-arg constructor for " + e.name);
		}
		return e.factory.create();
	}

	@Override
	public Boolean isMemberClass( Class cls ) {
		Entry e = byClass.get(cls);
		return e == null ? null : (e.flags & MEMBER) != 0;
	}

	@Override
	public Boolean isStatic( Class cls ) {
		Entry e = byClass.get(cls);
		return e == null ? null : (e.flags & STATIC) != 0;
	}

	@Override
	public String getName( Class cls ) {
		Entry e = byClass.get(cls);
		return e == null ? null : e.name;
	}

	@Override
	public String getSimpleName( Class cls ) {
		Entry e = byClass.get(cls);
		return e == null ? null : e.simpleName;
	}

	@Override
	public Class getSuperclass( Class cls ) {
		Entry e = byClass.get(cls);
		return e == null ? null : e.superclass;
	}
}

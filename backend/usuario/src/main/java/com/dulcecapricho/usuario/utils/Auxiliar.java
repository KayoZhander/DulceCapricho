package com.dulcecapricho.usuario.utils;

public class Auxiliar {

	public static String simplifyString(String string) {
		StringBuilder sb = new StringBuilder();
		for (String s : string.trim().split(" "))
			if (!s.isBlank())
				sb.append(s);
		return sb.toString();
	}

}

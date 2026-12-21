package com.kassmon.asm.lexer;

public enum TokenType {
	STATEMENT,
	REGISTER_KEYWORD,
	
	INTEGER,
	HEX,
	CHARACTER,
	
	REGISTER,
	
	LABEL,
	
	COMMENT,
	
	SPACE,
	NEWLINE,
	EOF

}

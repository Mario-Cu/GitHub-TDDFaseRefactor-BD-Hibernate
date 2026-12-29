package uva.tds.practica2_grupo8;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class UsuarioTest {
	
	Usuario usrNormal;
	
	@BeforeEach
	void setUp() {
		this.usrNormal = new Usuario("12345678Z","UsuarioNormal");
	}
	@Tag("Cobertura")
	@Test
	void testConstructorNIFNoValidoLetraDiferenteALaAsociada() {
		assertThrows(IllegalArgumentException.class,()->{
			new Usuario("12345678R","UsuarioU");
		});	
	}
	
	@Test
	void testConstructorUsuarioNombreLimiteInferior() {
		Usuario usr = new Usuario("12345678Z","A");
		assertEquals("12345678Z",usr.getNif());
		assertEquals("A",usr.getNombre());
	}
	
	@Test
	void testConstructorUsuarioNombreLimiteSuperior() {
		Usuario usr = new Usuario("22222222J","Usuario15caract");
		assertEquals("22222222J",usr.getNif());
		assertEquals("Usuario15caract",usr.getNombre());
	}

	@Test
	void testConstructorUsuarioNoValidoNombreMenorLimiteInferior() {
		assertThrows(IllegalArgumentException.class,()->{
			new Usuario("12345678Z","");
		});
	}
	
	@Test
	void testConstructorUsuarioNoValidoNombreMayorQueLimiteSuperior() {
		assertThrows(IllegalArgumentException.class,()->{
			new Usuario("12345678Z","Usuario15caracte");
		});
	}
	
	@Test
	void testConstructorUsuarioNoValidoNombreNulo() {
		assertThrows(IllegalArgumentException.class,()->{
			new Usuario("12345678Z",null);
		});
	}
	
	@Test
	void testConstructorUsuarioIgualaOtroPorNIF() {
		Usuario usr2 = new Usuario("12345678Z","UsuarioNormal");
		assertEquals(usrNormal,usr2);
	}
	@Tag("Cobertura")
	@Test
	void testConstructorUsuarioNoIgualaOtroPorNIF() {
		Usuario usr2 = new Usuario("11111111H","UsuarioNormal");
		assertNotEquals(usrNormal,usr2);
	}
	@Tag("Cobertura")
	@Test
	void testConstructorUsuarioNoIgualANull() {
		assertNotEquals(null,usrNormal);
	}
	
	@Test
	void testConstructorUsuarioNoValidoNIFNulo() {
		assertThrows(IllegalArgumentException.class,()->{
			new Usuario(null,"UsuarioNormal");
		});
	}
	
	
	@Test
	void testConstructorUsuarioNoValidoNIFMenorLimiteInferior() {
		assertThrows(IllegalArgumentException.class,()->{
			new Usuario("1234567Z","UsuarioNormal");
		});
	}
	
	@Test
	void testConstructorUsuarioNoValidoNIFMayorQueLimiteSuperior() {
		assertThrows(IllegalArgumentException.class,()->{
			new Usuario("123456781E","UsuarioNormal");
		});
	}
	
	@Test
	void testConstructorNoValidoUsoLetraI() {
		assertThrows(IllegalArgumentException.class,()->{
			new Usuario("123456781I","UsuarioI");
		});	
	}
	
	@Test
	void testConstructorNoValidoUsoLetraÑ() {
		assertThrows(IllegalArgumentException.class,()->{
			new Usuario("123456781Ñ","UsuarioÑ");
		});	
	}
	
	@Test
	void testConstructorNoValidoUsoLetraO() {
		assertThrows(IllegalArgumentException.class,()->{
			new Usuario("123456781O","UsuarioO");
		});	
	}
	
	@Test
	void testConstructorNoValidoUsoLetraU() {
		assertThrows(IllegalArgumentException.class,()->{
			new Usuario("123456781U","UsuarioU");
		});	
	}
	

	
}

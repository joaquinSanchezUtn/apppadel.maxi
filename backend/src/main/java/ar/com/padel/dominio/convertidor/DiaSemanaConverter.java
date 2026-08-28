package ar.com.padel.dominio.convertidor;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.time.DayOfWeek;

/**
 * Convierte {@link DayOfWeek} a un TINYINT ISO-8601 (lunes=1 .. domingo=7) y viceversa.
 *
 * Deliberadamente NO se usa {@code @Enumerated(ORDINAL)}: el ordinal de DayOfWeek arranca en 0
 * (MONDAY=0), lo que no coincide ni con el estándar ISO ni con {@link DayOfWeek#getValue()}.
 */
@Converter(autoApply = false)
public class DiaSemanaConverter implements AttributeConverter<DayOfWeek, Integer> {

	@Override
	public Integer convertToDatabaseColumn(DayOfWeek atributo) {
		return atributo == null ? null : atributo.getValue();
	}

	@Override
	public DayOfWeek convertToEntityAttribute(Integer dato) {
		return dato == null ? null : DayOfWeek.of(dato);
	}
}

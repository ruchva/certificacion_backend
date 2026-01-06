select 'Dirección Departamental de Educación de ' || case when d2.id_departamento =1 then 'La Paz' end title
	  ,'X - N° 4812348' serial
	  ,'En cumplimiento del Articulo 81 de la Constitución Política...' subtitle
	  ,'Diploma de Bachiller en Humanidades' denomination
	  ,'A favor de:' for_
	  ,e.nombre subject
	  ,'/images/image-03.jpg' photo
	  ,'/images/escudo.jpg' logo
      ,'Nacida (o) en, '
       || case when d2.id_departamento =1 then 'La Paz' end ||'- Bolivia,
       el '|| e.fecha_nacimiento ||'.,
       Al haber concluido estudios de Educación Secundaria Comunitaria Productiva,
       Emitido en la ciudad de '|| case when d2.id_departamento =1 then 'La Paz' end ||', el '|| t.fecha_limite ||'.' content
from estudiantes e
	join proyecto.tramites t on t.id_estudiante  =e.id_estudiante
	join proyecto.colegios c on c.id_colegio =e.id_colegio
	join proyecto.distritos d on d.id_distrito =c.id_distrito
	join proyecto.municipios m on m.id_municipio =d.id_municipio
	join proyecto.departamentos d2 on d2.id_departamento =m.id_departamento
where c.id_colegio =1
--where d.id_distrito =1
--where m.id_municipio =1
--where d2.id_departamento =1
;

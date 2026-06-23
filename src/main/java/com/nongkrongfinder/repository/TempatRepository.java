package com.nongkrongfinder.repository;

import com.nongkrongfinder.entity.Tempat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TempatRepository extends JpaRepository<Tempat, Long> {

	@Query("select t from Tempat t where lower(t.nama_tempat) like lower(concat('%', :q, '%'))")
	java.util.List<Tempat> searchByNama(@Param("q") String q);

	java.util.List<Tempat> findByKategori(String kategori);

	@Query("select t from Tempat t where lower(t.nama_tempat) like lower(concat('%', :q, '%')) and t.kategori = :kategori")
	java.util.List<Tempat> searchByNamaAndKategori(@Param("q") String q, @Param("kategori") String kategori);

	@Query("select distinct t.kategori from Tempat t where t.kategori is not null")
	java.util.List<String> findDistinctKategori();

}
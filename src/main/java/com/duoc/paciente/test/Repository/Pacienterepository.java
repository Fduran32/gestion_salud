
package com.duoc.paciente.test.Repository;

import com.duoc.paciente.test.Model.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;



@Repository
public interface Pacienterepository extends JpaRepository<Paciente, Long> {


}
package com.JwtCode.Repository;

import com.JwtCode.entities.Choice;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChoiceRepository extends CrudRepository<Choice,Long> {
}

package com.linkjobs.repository.specification;

import com.linkjobs.entity.Vacante;
import com.linkjobs.entity.VacanteEstado;
import com.linkjobs.entity.VacanteSkill;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

public final class VacanteSpecification {

    private VacanteSpecification() {
    }

    public static Specification<Vacante> hasCiudad(String ciudad) {
        return (root, query, criteriaBuilder) -> {
            if (ciudad == null || ciudad.isBlank()) {
                return null;
            }

            return criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("ciudad")),
                    "%" + ciudad.trim().toLowerCase() + "%");
        };
    }

    public static Specification<Vacante> isRemoto(Boolean remoto) {
        return (root, query, criteriaBuilder) ->
                remoto == null ? null : criteriaBuilder.equal(root.get("remoto"), remoto);
    }

    public static Specification<Vacante> hasEstado(VacanteEstado estado) {
        return (root, query, criteriaBuilder) ->
                estado == null ? null : criteriaBuilder.equal(root.get("estado"), estado);
    }

    public static Specification<Vacante> hasSalarioMinimo(Integer salarioMin) {
        return (root, query, criteriaBuilder) ->
                salarioMin == null ? null : criteriaBuilder.greaterThanOrEqualTo(root.get("salarioMin"), salarioMin);
    }

    public static Specification<Vacante> hasSkillIds(List<Long> skillIds) {
        return (root, query, criteriaBuilder) -> {
            if (skillIds == null || skillIds.isEmpty() || query == null) {
                return null;
            }

            query.distinct(true);

            Subquery<Long> subquery = query.subquery(Long.class);
            var subRoot = subquery.from(Vacante.class);
            Join<Vacante, VacanteSkill> skillsJoin = subRoot.join("skills");

            Predicate sameVacante = criteriaBuilder.equal(subRoot.get("id"), root.get("id"));
            Predicate containsSkills = skillsJoin.get("skill").get("id").in(skillIds);
            Predicate requiredSkill = criteriaBuilder.isTrue(skillsJoin.get("requerido"));

            subquery.select(subRoot.get("id"))
                    .where(criteriaBuilder.and(sameVacante, containsSkills, requiredSkill))
                    .groupBy(subRoot.get("id"))
                    .having(criteriaBuilder.equal(
                            criteriaBuilder.countDistinct(skillsJoin.get("skill").get("id")),
                            (long) skillIds.size()));

            return criteriaBuilder.exists(subquery);
        };
    }
}

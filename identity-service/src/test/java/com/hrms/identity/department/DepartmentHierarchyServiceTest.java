package com.hrms.identity.department;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DepartmentHierarchyServiceTest {

  @Mock
  private DepartmentRepository departmentRepository;

  @InjectMocks
  private DepartmentHierarchyService service;

  @Test
  void managedSubtreeIds_includesChildrenAndGrandchildren() {
    UUID managerId = UUID.randomUUID();
    UUID rootId = UUID.randomUUID();
    UUID childId = UUID.randomUUID();
    UUID grandchildId = UUID.randomUUID();
    UUID otherId = UUID.randomUUID();
    when(departmentRepository.findIdsByManager_IdAndStatus(managerId, DepartmentStatus.ACTIVE))
        .thenReturn(List.of(rootId));
    when(departmentRepository.findAllActiveWithManager()).thenReturn(List.of(
        department(rootId, null),
        department(childId, rootId),
        department(grandchildId, childId),
        department(otherId, null)));

    List<UUID> ids = service.managedSubtreeIds(managerId);

    assertThat(ids).containsExactlyInAnyOrder(rootId, childId, grandchildId);
    assertThat(ids).doesNotContain(otherId);
  }

  @Test
  void managedSubtreeIds_noManagedDepartment_skipsTreeLoad() {
    UUID managerId = UUID.randomUUID();
    when(departmentRepository.findIdsByManager_IdAndStatus(managerId, DepartmentStatus.ACTIVE))
        .thenReturn(List.of());

    assertThat(service.managedSubtreeIds(managerId)).isEmpty();
    verify(departmentRepository, never()).findAllActiveWithManager();
  }

  @Test
  void subtreeIds_emptyRoots_returnsEmpty() {
    assertThat(service.subtreeIds(Set.of())).isEmpty();
    verify(departmentRepository, never()).findAllActiveWithManager();
  }

  @Test
  void subtreeIds_cycleInData_doesNotLoop() {
    UUID first = UUID.randomUUID();
    UUID second = UUID.randomUUID();
    when(departmentRepository.findAllActiveWithManager()).thenReturn(List.of(
        department(first, second),
        department(second, first)));

    Set<UUID> ids = service.subtreeIds(List.of(first));

    assertThat(ids).containsExactlyInAnyOrder(first, second);
  }

  private static Department department(UUID id, UUID parentId) {
    Department department = new Department();
    department.setId(id);
    department.setCode(id.toString());
    department.setName(id.toString());
    department.setStatus(DepartmentStatus.ACTIVE);
    if (parentId != null) {
      Department parent = new Department();
      parent.setId(parentId);
      department.setParent(parent);
    }
    return department;
  }
}

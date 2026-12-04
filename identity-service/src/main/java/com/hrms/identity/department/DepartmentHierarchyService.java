package com.hrms.identity.department;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Tính phạm vi phòng ban theo cây: phòng được quản lý + toàn bộ phòng con/cháu
 * đang ACTIVE. Dùng chung cho employee/contract scope và các kiểm tra vòng đời.
 */
@Service
@RequiredArgsConstructor
public class DepartmentHierarchyService {

  private final DepartmentRepository departmentRepository;

  /** Id phòng ACTIVE mà {@code managerId} quản lý trực tiếp, mở rộng toàn bộ subtree. */
  public List<UUID> managedSubtreeIds(UUID managerId) {
    List<UUID> roots = departmentRepository.findIdsByManager_IdAndStatus(
        managerId, DepartmentStatus.ACTIVE);
    if (roots.isEmpty()) {
      return List.of();
    }
    return List.copyOf(subtreeIds(roots));
  }

  /**
   * Mở rộng các root id thành toàn bộ id trong cây (chỉ phòng ACTIVE).
   * Có visited set để dữ liệu cây lỗi/cycle không gây lặp vô hạn.
   */
  public Set<UUID> subtreeIds(Collection<UUID> rootIds) {
    if (rootIds == null || rootIds.isEmpty()) {
      return Set.of();
    }
    List<Department> active = departmentRepository.findAllActiveWithManager();
    Map<UUID, List<UUID>> childrenByParent = new HashMap<>();
    for (Department department : active) {
      if (department.getParentId() != null) {
        childrenByParent.computeIfAbsent(department.getParentId(), key -> new ArrayList<>())
            .add(department.getId());
      }
    }

    Set<UUID> result = new LinkedHashSet<>();
    Deque<UUID> queue = new ArrayDeque<>(rootIds);
    while (!queue.isEmpty()) {
      UUID id = queue.removeFirst();
      if (!result.add(id)) {
        continue;
      }
      for (UUID child : childrenByParent.getOrDefault(id, List.of())) {
        if (!result.contains(child)) {
          queue.addLast(child);
        }
      }
    }
    return result;
  }
}

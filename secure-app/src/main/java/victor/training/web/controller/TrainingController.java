package victor.training.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.owasp.html.PolicyFactory;
import org.owasp.html.Sanitizers;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import victor.training.web.controller.dto.TrainingDto;
import victor.training.web.controller.dto.TrainingSearchCriteria;
import victor.training.web.entity.Training;
import victor.training.web.entity.User;
import victor.training.web.repo.TrainingRepo;
import victor.training.web.repo.UserRepo;
import victor.training.web.service.TrainingService;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("api/trainings")
public class TrainingController {
  private final TrainingService trainingService;
  private final UserRepo userRepo;
  private final TrainingRepo trainingRepo;

  @GetMapping
  public List<TrainingDto> getAll() {
    List<TrainingDto> dtos = trainingService.getAllTrainings();
    for (TrainingDto dto : dtos) {
      dto.description = Sanitizers.BLOCKS.and(Sanitizers.FORMATTING).sanitize(dto.description);
    }
    return dtos;
  }

  @PostMapping("search")
  public List<TrainingDto> search(@RequestBody TrainingSearchCriteria criteria) {
    List<TrainingDto> dtos = trainingService.search(criteria);
    for (TrainingDto dto : dtos) {
      dto.description = Sanitizers.BLOCKS.and(Sanitizers.FORMATTING).sanitize(dto.description);
    }
    return dtos;
  }

  @GetMapping("{id}")
  public TrainingDto get(@PathVariable long id) {
    TrainingDto dto = trainingService.getTrainingById(id);
    dto.description = Sanitizers.BLOCKS.and(Sanitizers.FORMATTING).sanitize(dto.description);
    return dto;
  }

  @PostMapping
  public void create(@RequestBody @Valid TrainingDto dto) {
    dto.description = Sanitizers.BLOCKS.and(Sanitizers.FORMATTING).sanitize(dto.description);
    trainingService.createTraining(dto);
  }

  @PutMapping("{trainingId}")
  public void update(@PathVariable Long trainingId, @RequestBody @Valid TrainingDto dto) {
    dto.id = trainingId;
    dto.description = Sanitizers.BLOCKS.and(Sanitizers.FORMATTING).sanitize(dto.description);
    trainingService.updateTraining(dto);
  }

  // TODO 1 only ROLE_ADMIN can delete trainings

  @Secured("ROLE_ADMIN")
//  @PreAuthorize("hasRole('ROLE_POWER')") // equivalent

  // TODO 2 also ROLE_POWER can delete trainings
  //  => move to fine-grained role: ROLE_TRAINING_DELETE
// fine-grained role
//  @Secured("ROLE_TRAINING_DELETE")

  // TODO 3 To delete it, current user.managedTrainingIds must include training.teacher.id
  //  a) ad-hoc in this method
  //  b) @permissionService.canDeleteTraining(#trainingId) => see PermissionService
  //  c) hasPermission(..) => see PermissionEvaluatorImpl
//  @PreAuthorize("@permissionService.canDeleteTraining(#trainingId)") // b
//  @PreAuthorize("hasPermission(#trainingId, 'TRAINING', 'WRITE')") // c

  @DeleteMapping("{trainingId}")
  public void delete(@PathVariable Long trainingId) {
    // a)
//    Training training = trainingRepo.findById(trainingId).orElseThrow();
//    String username = SecurityContextHolder.getContext().getAuthentication().getName();
//    User user = userRepo.findByUsername(username).orElseThrow();
//    if (!user.getManagedTeacherIds().contains(training.getTeacher().getId())) {
//      throw new SecurityException("You cannot delete training because you are not a manager for this teacher " + training.getTeacher().getName());
//    }

    trainingService.deleteById(trainingId);
  }

  private static String sanitizeRichText(String description) {
    // allows only <b>,<i>... = "allow-list"
    // also see RichTextSanitizerAspect
    PolicyFactory sanitizer = Sanitizers.FORMATTING.and(Sanitizers.BLOCKS);
    return sanitizer.sanitize(description);
  }
}

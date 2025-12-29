package com.vuz.university.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.vuz.university.entity.Group;
import com.vuz.university.entity.Student;
import com.vuz.university.entity.Teacher;
import com.vuz.university.grpc.DepartmentRequest;
import com.vuz.university.grpc.Empty;
import com.vuz.university.grpc.GetUserRequest;
import com.vuz.university.grpc.GroupListResponse;
import com.vuz.university.grpc.GroupNameRequest;
import com.vuz.university.grpc.GroupRequest;
import com.vuz.university.grpc.GroupResponse;
import com.vuz.university.grpc.StudentListResponse;
import com.vuz.university.grpc.StudentRequest;
import com.vuz.university.grpc.StudentResponse;
import com.vuz.university.grpc.TeacherListResponse;
import com.vuz.university.grpc.TeacherRequest;
import com.vuz.university.grpc.TeacherResponse;
import com.vuz.university.grpc.UniversityServiceGrpc;
import com.vuz.university.grpc.UniversityStatsResponse;
import com.vuz.university.repository.GroupRepository;
import com.vuz.university.repository.StudentRepository;
import com.vuz.university.repository.TeacherRepository;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService
@Service
@RequiredArgsConstructor
public class GrpcServerService extends UniversityServiceGrpc.UniversityServiceImplBase {
    
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final GroupRepository groupRepository;
    
    // === Student Methods ===
    @Override
    public void createStudent(StudentRequest request, StreamObserver<StudentResponse> responseObserver) {
        try {
            Group group = groupRepository.findByName(request.getGroupName())
                    .orElseThrow(() -> new RuntimeException("Group not found: " + request.getGroupName()));
            
            Student student = new Student();
            student.setUsername(request.getUsername());
            student.setPassword(request.getPassword());
            student.setFirstName(request.getFirstName());
            student.setLastName(request.getLastName());
            
            if (request.hasMiddleName()) {
                student.setMiddleName(request.getMiddleName());
            }
            
            student.setStudentNumber(request.getStudentNumber());
            student.setDepartment(request.getDepartment());
            student.setGroup(group);
            student.setEntryYear(request.getEntryYear());
            
            Student savedStudent = studentRepository.save(student);
            
            StudentResponse response = buildStudentResponse(savedStudent);
            responseObserver.onNext(response);
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL
                .withDescription("Error creating student: " + e.getMessage())
                .asRuntimeException());
        }
    }
    
    @Override
    public void getStudent(GetUserRequest request, StreamObserver<StudentResponse> responseObserver) {
        try {
            Student student = null;
            
            if (request.hasId() && request.getId() > 0) {
                student = studentRepository.findById(request.getId())
                        .orElseThrow(() -> new RuntimeException("Student not found"));
            } else if (request.hasUsername() && !request.getUsername().isEmpty()) {
                student = studentRepository.findByUsername(request.getUsername())
                        .orElseThrow(() -> new RuntimeException("Student not found"));
            } else if (request.hasNumber() && !request.getNumber().isEmpty()) {
                student = studentRepository.findByStudentNumber(request.getNumber())
                        .orElseThrow(() -> new RuntimeException("Student not found"));
            }
            
            if (student != null) {
                StudentResponse response = buildStudentResponse(student);
                responseObserver.onNext(response);
            } else {
                responseObserver.onError(Status.NOT_FOUND
                    .withDescription("Student not found")
                    .asRuntimeException());
            }
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL
                .withDescription("Error getting student: " + e.getMessage())
                .asRuntimeException());
        }
    }
    
    @Override
    public void getAllStudents(Empty request, StreamObserver<StudentListResponse> responseObserver) {
        try {
            List<Student> students = studentRepository.findByIsActiveTrue();
            
            StudentListResponse.Builder responseBuilder = StudentListResponse.newBuilder();
            
            for (Student student : students) {
                responseBuilder.addStudents(buildStudentResponse(student));
            }
            
            responseBuilder.setCount(students.size());
            
            responseObserver.onNext(responseBuilder.build());
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL
                .withDescription("Error getting students: " + e.getMessage())
                .asRuntimeException());
        }
    }
    
    @Override
    public void getStudentsByGroup(GroupNameRequest request, StreamObserver<StudentListResponse> responseObserver) {
        try {
            List<Student> students = studentRepository.findByGroupName(request.getGroupName());
            
            StudentListResponse.Builder responseBuilder = StudentListResponse.newBuilder();
            
            for (Student student : students) {
                responseBuilder.addStudents(buildStudentResponse(student));
            }
            
            responseBuilder.setCount(students.size());
            
            responseObserver.onNext(responseBuilder.build());
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL
                .withDescription("Error getting students by group: " + e.getMessage())
                .asRuntimeException());
        }
    }
    
    @Override
    public void getStudentsByDepartment(DepartmentRequest request, StreamObserver<StudentListResponse> responseObserver) {
        try {
            List<Student> students = studentRepository.findByDepartment(request.getDepartment());
            
            StudentListResponse.Builder responseBuilder = StudentListResponse.newBuilder();
            
            for (Student student : students) {
                responseBuilder.addStudents(buildStudentResponse(student));
            }
            
            responseBuilder.setCount(students.size());
            
            responseObserver.onNext(responseBuilder.build());
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL
                .withDescription("Error getting students by department: " + e.getMessage())
                .asRuntimeException());
        }
    }
    
    // === Teacher Methods ===
    @Override
    public void createTeacher(TeacherRequest request, StreamObserver<TeacherResponse> responseObserver) {
        try {
            Teacher teacher = new Teacher();
            teacher.setUsername(request.getUsername());
            teacher.setPassword(request.getPassword());
            teacher.setFirstName(request.getFirstName());
            teacher.setLastName(request.getLastName());
            
            if (request.hasMiddleName()) {
                teacher.setMiddleName(request.getMiddleName());
            }
            
            teacher.setEmployeeNumber(request.getEmployeeNumber());
            teacher.setDepartment(request.getDepartment());
            
            if (request.hasAcademicDegree()) {
                teacher.setAcademicDegree(request.getAcademicDegree());
            }
            
            if (request.hasPosition()) {
                teacher.setPosition(request.getPosition());
            }
            
            Teacher savedTeacher = teacherRepository.save(teacher);
            
            TeacherResponse response = buildTeacherResponse(savedTeacher);
            responseObserver.onNext(response);
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL
                .withDescription("Error creating teacher: " + e.getMessage())
                .asRuntimeException());
        }
    }
    
    @Override
    public void getAllTeachers(Empty request, StreamObserver<TeacherListResponse> responseObserver) {
        try {
            List<Teacher> teachers = teacherRepository.findByIsActiveTrue();
            
            TeacherListResponse.Builder responseBuilder = TeacherListResponse.newBuilder();
            teachers.forEach(teacher -> 
                responseBuilder.addTeachers(buildTeacherResponse(teacher)));
            responseBuilder.setCount(teachers.size());
            
            responseObserver.onNext(responseBuilder.build());
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL
                .withDescription("Error getting teachers: " + e.getMessage())
                .asRuntimeException());
        }
    }
    
    @Override
    public void getTeachersByDepartment(DepartmentRequest request, StreamObserver<TeacherListResponse> responseObserver) {
        try {
            List<Teacher> teachers = teacherRepository.findByDepartment(request.getDepartment());
            
            TeacherListResponse.Builder responseBuilder = TeacherListResponse.newBuilder();
            teachers.forEach(teacher -> 
                responseBuilder.addTeachers(buildTeacherResponse(teacher)));
            responseBuilder.setCount(teachers.size());
            
            responseObserver.onNext(responseBuilder.build());
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL
                .withDescription("Error getting teachers by department: " + e.getMessage())
                .asRuntimeException());
        }
    }
    
    // === Group Methods ===
    @Override
    public void createGroup(GroupRequest request, StreamObserver<GroupResponse> responseObserver) {
        try {
            Group group = new Group();
            group.setName(request.getName());
            group.setDepartment(request.getDepartment());
            group.setCourseNumber(request.getCourseNumber());
            
            Group savedGroup = groupRepository.save(group);
            
            GroupResponse response = buildGroupResponse(savedGroup);
            responseObserver.onNext(response);
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL
                .withDescription("Error creating group: " + e.getMessage())
                .asRuntimeException());
        }
    }
    
    @Override
    public void getGroup(GroupNameRequest request, StreamObserver<GroupResponse> responseObserver) {
        try {
            Group group = groupRepository.findByName(request.getGroupName())
                    .orElseThrow(() -> new RuntimeException("Group not found"));
            
            GroupResponse response = buildGroupResponse(group);
            responseObserver.onNext(response);
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL
                .withDescription("Error getting group: " + e.getMessage())
                .asRuntimeException());
        }
    }
    
    @Override
    public void getAllGroups(Empty request, StreamObserver<GroupListResponse> responseObserver) {
        try {
            List<Group> groups = groupRepository.findByIsActiveTrue();
            
            GroupListResponse.Builder responseBuilder = GroupListResponse.newBuilder();
            
            for (Group group : groups) {
                responseBuilder.addGroups(buildGroupResponse(group));
            }
            
            responseBuilder.setCount(groups.size());
            
            responseObserver.onNext(responseBuilder.build());
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL
                .withDescription("Error getting groups: " + e.getMessage())
                .asRuntimeException());
        }
    }
    
    @Override
    public void getGroupsByDepartment(DepartmentRequest request, StreamObserver<GroupListResponse> responseObserver) {
        try {
            List<Group> groups = groupRepository.findByDepartment(request.getDepartment());
            
            GroupListResponse.Builder responseBuilder = GroupListResponse.newBuilder();
            
            for (Group group : groups) {
                responseBuilder.addGroups(buildGroupResponse(group));
            }
            
            responseBuilder.setCount(groups.size());
            
            responseObserver.onNext(responseBuilder.build());
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL
                .withDescription("Error getting groups by department: " + e.getMessage())
                .asRuntimeException());
        }
    }
    
    // === Statistics ===
    @Override
    public void getUniversityStats(Empty request, StreamObserver<UniversityStatsResponse> responseObserver) {
        try {
            long studentCount = studentRepository.count();
            long teacherCount = teacherRepository.count();
            long groupCount = groupRepository.count();
            
            UniversityStatsResponse response = UniversityStatsResponse.newBuilder()
                .setTotalStudents(studentCount)
                .setTotalTeachers(teacherCount)
                .setTotalGroups(groupCount)
                .build();
            
            responseObserver.onNext(response);
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL
                .withDescription("Error getting stats: " + e.getMessage())
                .asRuntimeException());
        }
    }
    
    // === Helper Methods ===
    private StudentResponse buildStudentResponse(Student student) {
        StudentResponse.Builder builder = StudentResponse.newBuilder()
            .setId(student.getId())
            .setUsername(student.getUsername())
            .setFirstName(student.getFirstName())
            .setLastName(student.getLastName())
            .setStudentNumber(student.getStudentNumber())
            .setDepartment(student.getDepartment())
            .setEntryYear(student.getEntryYear())
            .setIsActive(student.getIsActive())
            .setFullName(student.getFullName());
        
        if (student.getMiddleName() != null && !student.getMiddleName().isEmpty()) {
            builder.setMiddleName(student.getMiddleName());
        }
        
        if (student.getGroup() != null) {
            builder.setGroupName(student.getGroup().getName());
        }
        
        return builder.build();
    }
    
    private TeacherResponse buildTeacherResponse(Teacher teacher) {
        TeacherResponse.Builder builder = TeacherResponse.newBuilder()
            .setId(teacher.getId())
            .setUsername(teacher.getUsername())
            .setFirstName(teacher.getFirstName())
            .setLastName(teacher.getLastName())
            .setEmployeeNumber(teacher.getEmployeeNumber())
            .setDepartment(teacher.getDepartment())
            .setIsActive(teacher.getIsActive())
            .setFullName(teacher.getFullName());
        
        if (teacher.getMiddleName() != null && !teacher.getMiddleName().isEmpty()) {
            builder.setMiddleName(teacher.getMiddleName());
        }
        
        if (teacher.getAcademicDegree() != null && !teacher.getAcademicDegree().isEmpty()) {
            builder.setAcademicDegree(teacher.getAcademicDegree());
        }
        
        if (teacher.getPosition() != null && !teacher.getPosition().isEmpty()) {
            builder.setPosition(teacher.getPosition());
        }
        
        return builder.build();
    }
    
    private GroupResponse buildGroupResponse(Group group) {
        return GroupResponse.newBuilder()
            .setId(group.getId())
            .setName(group.getName())
            .setDepartment(group.getDepartment())
            .setCourseNumber(group.getCourseNumber())
            .setStudentCount(group.getStudentCount())
            .setIsActive(group.getIsActive())
            .build();
    }
}
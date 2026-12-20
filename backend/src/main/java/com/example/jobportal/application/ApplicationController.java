package com.example.jobportal.application;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipInputStream;
import java.io.ByteArrayInputStream;

@RestController @RequestMapping("/api")
public class ApplicationController {
    private final JdbcTemplate db; private final Path uploadDir;
    public ApplicationController(JdbcTemplate db,@Value("${app.upload-dir}") String dir) { this.db=db; this.uploadDir=Path.of(dir).toAbsolutePath().normalize(); }
    @PostMapping("/jobs/{jobId}/applications") @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Object> apply(@PathVariable long jobId,@RequestParam("resume") MultipartFile resume,HttpSession session) {
        if(!"CANDIDATE".equals(session.getAttribute("role"))) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Candidates only");
        if(db.queryForObject("SELECT COUNT(*) FROM jobs WHERE id=? AND is_active=1",Long.class,jobId)==0) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Job is closed or does not exist");
        if(resume.isEmpty()||resume.getSize()>5_000_000) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Resume must be under 5 MB");
        String original=Objects.requireNonNullElse(resume.getOriginalFilename(),"resume.pdf");
        String extension=original.toLowerCase().endsWith(".pdf")?".pdf":original.toLowerCase().endsWith(".docx")?".docx":null;
        if(extension==null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Upload PDF or DOCX only");
        try {
            byte[] bytes=resume.getBytes();
            if(!validResume(bytes,extension)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"File contents do not match a valid PDF/DOCX resume");
            Files.createDirectories(uploadDir); String saved=UUID.randomUUID()+extension; Path target=uploadDir.resolve(saved).normalize(); if(!target.startsWith(uploadDir)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST); Files.write(target,bytes,StandardOpenOption.CREATE_NEW);
            try {
                long candidate=(Long)session.getAttribute("userId");
                db.update("INSERT INTO applications(job_id,candidate_id,resume_name,resume_path) VALUES(?,?,?,?)",jobId,candidate,Path.of(original).getFileName().toString(),saved);
                return Map.of("message","Application submitted");
            } catch(Exception ex) { Files.deleteIfExists(target); throw ex; }
        } catch(ResponseStatusException ex) { throw ex; }
          catch(org.springframework.dao.DuplicateKeyException ex) { throw new ResponseStatusException(HttpStatus.CONFLICT,"Already applied"); }
          catch(Exception ex) { throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"Unable to save application"); }
    }
    private boolean validResume(byte[] bytes,String extension) throws Exception {
        if(extension.equals(".pdf")) return bytes.length>5 && new String(bytes,0,5,java.nio.charset.StandardCharsets.US_ASCII).equals("%PDF-");
        if(bytes.length<4 || bytes[0]!='P' || bytes[1]!='K') return false;
        boolean contentTypes=false,wordDocument=false;
        try(ZipInputStream zip=new ZipInputStream(new ByteArrayInputStream(bytes))) { java.util.zip.ZipEntry entry;while((entry=zip.getNextEntry())!=null){if(entry.getName().equals("[Content_Types].xml"))contentTypes=true;if(entry.getName().equals("word/document.xml"))wordDocument=true;} }
        return contentTypes&&wordDocument;
    }
    @GetMapping("/applications/mine") public List<Map<String,Object>> mine(HttpSession session) {
        if(!"CANDIDATE".equals(session.getAttribute("role"))) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return db.query("SELECT a.id,a.status,a.created_at,j.title,j.company,j.location FROM applications a JOIN jobs j ON j.id=a.job_id WHERE a.candidate_id=? ORDER BY a.created_at DESC",(rs,n)->Map.of("id",rs.getLong("id"),"status",rs.getString("status"),"appliedAt",rs.getTimestamp("created_at").toInstant().toString(),"title",rs.getString("title"),"company",rs.getString("company"),"location",rs.getString("location")),session.getAttribute("userId"));
    }
    @GetMapping("/recruiter/applications") public List<Map<String,Object>> recruiterApps(HttpSession session) {
        if(!"RECRUITER".equals(session.getAttribute("role"))) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return db.query("SELECT a.id,a.status,a.created_at,u.full_name,j.title FROM applications a JOIN users u ON u.id=a.candidate_id JOIN jobs j ON j.id=a.job_id WHERE j.recruiter_id=? ORDER BY a.created_at DESC",(rs,n)->Map.of("id",rs.getLong("id"),"status",rs.getString("status"),"appliedAt",rs.getTimestamp("created_at").toInstant().toString(),"candidate",rs.getString("full_name"),"jobTitle",rs.getString("title")),session.getAttribute("userId"));
    }
    @GetMapping("/recruiter/applications/{id}/resume") public ResponseEntity<Resource> resume(@PathVariable long id,HttpSession session) {
        if(!"RECRUITER".equals(session.getAttribute("role"))) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        var row=db.query("SELECT a.resume_path,a.resume_name FROM applications a JOIN jobs j ON j.id=a.job_id WHERE a.id=? AND j.recruiter_id=?",(rs,n)->Map.of("path",rs.getString("resume_path"),"name",rs.getString("resume_name")),id,session.getAttribute("userId"));
        if(row.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        Path file=uploadDir.resolve((String)row.get(0).get("path")).normalize();
        if(!file.startsWith(uploadDir)||!Files.isRegularFile(file)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        Resource resource=new FileSystemResource(file);
        String safeName=((String)row.get(0).get("name")).replaceAll("[\\r\\n\\\"]","_");
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM).header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=\""+safeName+"\"").body(resource);
    }
    @PatchMapping("/applications/{id}/status") public Map<String,Object> status(@PathVariable long id,@RequestBody Map<String,String> body,HttpSession session) {
        if(!"RECRUITER".equals(session.getAttribute("role"))) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        String status=body.get("status"); Set<String> allowed=Set.of("REVIEWING","SHORTLISTED","REJECTED","HIRED");
        if(status==null || !allowed.contains(status)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid status");
        Long owned=db.queryForObject("SELECT COUNT(*) FROM applications a JOIN jobs j ON j.id=a.job_id WHERE a.id=? AND j.recruiter_id=?",Long.class,id,session.getAttribute("userId"));
        if(owned==null || owned==0) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        db.update("UPDATE applications SET status=? WHERE id=?",status,id); return Map.of("status",status);
    }
}

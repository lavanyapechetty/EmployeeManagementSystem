package com.mvc.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import com.mvc.model.Employee;
import com.mvc.repository.EmployeeRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class EmployeeController {
	
	private EmployeeRepository repository;

	public EmployeeController(EmployeeRepository repository) {
		super();
		this.repository = repository;
	}
	@RequestMapping("/save")
	public ModelAndView saveEmployee(@ModelAttribute Employee obj) {
		Employee emp = repository.save(obj);
		ModelAndView mv = new ModelAndView("register.jsp");
		if(emp != null) {
			mv.addObject("status", "Employee registered successfully");
		}
		else {
			mv.addObject("status", "Error in adding employee");
		}
		return mv;
	}
	@RequestMapping("/login")
	public ModelAndView checkLogin(@RequestParam String email, @RequestParam String password, HttpSession session) {
		ModelAndView mv;
		if(email.equals("admin@codegnan.com") && password.equals("admin@123")) {
			mv = new ModelAndView("admin.jsp");
			session.setAttribute("email", email);
		}else {
			Employee obj = repository.findByEmailAndPassword(email,password).orElse(new Employee());
					if(obj.getId() != 0) {
						mv = new ModelAndView("employee.jsp");
						session.setAttribute("email", email);
					}else {
						mv = new ModelAndView("login.jsp");
						mv.addObject("status", "Invalid");
						
					}
		    }
		return mv;
	}
	@RequestMapping("/findAll")
	public ModelAndView getAllEmployee() {
		List<Employee> empList = repository.findAll();
		ModelAndView mv = new ModelAndView("viewemps.jsp");
		mv.addObject("empList", empList);
		return mv;
	}
	@RequestMapping("/findByEmail")
	public ModelAndView searchEmployee(@RequestParam String email) {
		Employee obj = repository.findByEmail(email).orElse(new Employee());
		ModelAndView mv;
		if(obj.getId() != 0) {
			mv = new ModelAndView("viewemp.jsp");
			mv.addObject("employee", obj);
		}else {
			mv = new ModelAndView("search.jsp");
			mv.addObject("status", "Employeee not found.....");
		}
		return mv;
		}
	
		@RequestMapping("/edituser")
		public  ModelAndView updateEmployee(@ModelAttribute Employee employee){
		Employee obj = repository.findById(employee.getId()).get();
			employee.setPassword(obj.getPassword());
			repository.save(employee);
			ModelAndView mv = new ModelAndView("findAll");
			return mv;
		}
		@RequestMapping("/delete")
		public ModelAndView deleteEmployee(@RequestParam int id){
		 repository.deleteById(id);
			ModelAndView mv = new ModelAndView("findAll");
			return mv;
		
	}
		@RequestMapping("/logout")
		public ModelAndView logout(HttpSession session){
			 session.invalidate();
				ModelAndView mv = new ModelAndView("index.jsp");
				return mv;
		}
		@RequestMapping("/viewprofile")
		public ModelAndView ViewProfile(HttpSession session){
			String email = (String)session.getAttribute("email");
			Employee obj = repository.findByEmail(email).orElse(new Employee());
			ModelAndView mv = new ModelAndView("viewprofile.jsp");
		    mv.addObject("employee", obj);
			return mv;
			}
		
	
	

}

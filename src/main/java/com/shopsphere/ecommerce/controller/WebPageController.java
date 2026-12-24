package com.shopsphere.ecommerce.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletResponse;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@Controller
public class WebPageController {

	private final List<ContactQuery> queries = new CopyOnWriteArrayList<>();
	private final AtomicLong queryId = new AtomicLong(1);

	@RequestMapping(value = "/home", method = RequestMethod.GET)
	public String homePage() {
		return "home";
	}

	@RequestMapping(value = "/about", method = RequestMethod.GET)
	public String about() {
		return "about";
	}

	@RequestMapping(value = "/contact", method = RequestMethod.GET)
	public String contact() {
		return "contact";
	}

	@PostMapping("/contact")
	public String submitContact(@RequestParam String name, @RequestParam String email, @RequestParam String subject,
			@RequestParam String message, RedirectAttributes redirectAttributes) {
		queries.add(new ContactQuery(queryId.getAndIncrement(), name.trim(), email.trim(), subject.trim(),
				message.trim(), LocalDateTime.now(), "NEW"));
		redirectAttributes.addFlashAttribute("sent", true);
		return "redirect:/contact";
	}

	@RequestMapping(value = "/projects", method = RequestMethod.GET)
	public String projects() {
		return "projects";
	}

//	@GetMapping("/dashboard")
//	public String dashboard(Model model) {
//		List<ContactQuery> orderedQueries = new ArrayList<>(queries);
//		orderedQueries.sort(Comparator.comparing(ContactQuery::getCreatedAt).reversed());
//
//		model.addAttribute("queries", orderedQueries);
//		model.addAttribute("totalQueries", orderedQueries.size());
//		model.addAttribute("newQueries", orderedQueries.stream().filter(query -> "NEW".equals(query.getStatus())).count());
//		model.addAttribute("repliedQueries", orderedQueries.stream().filter(query -> "REPLIED".equals(query.getStatus())).count());
//		return "dashboard";
//	}

	@GetMapping("/dashboard")
	public String dashboard(HttpServletResponse response) {

		response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
		response.setHeader("Pragma", "no-cache");
		response.setDateHeader("Expires", 0);

		return "dashboard";
	}

	@PostMapping("/dashboard/query/{id}/status")
	public String updateQueryStatus(@PathVariable long id, @RequestParam String status) {
		for (ContactQuery query : queries) {
			if (query.getId() == id && List.of("NEW", "READ", "REPLIED").contains(status)) {
				query.setStatus(status);
				break;
			}
		}
		return "redirect:/dashboard";
	}

	@PostMapping("/dashboard/query/{id}/delete")
	public String deleteQuery(@PathVariable long id) {
		queries.removeIf(query -> query.getId() == id);
		return "redirect:/dashboard";
	}

	public static class ContactQuery {
		private final long id;
		private final String name;
		private final String email;
		private final String subject;
		private final String message;
		private final LocalDateTime createdAt;
		private String status;

		public ContactQuery(long id, String name, String email, String subject, String message, LocalDateTime createdAt,
				String status) {
			this.id = id;
			this.name = name;
			this.email = email;
			this.subject = subject;
			this.message = message;
			this.createdAt = createdAt;
			this.status = status;
		}

		public long getId() {
			return id;
		}

		public String getName() {
			return name;
		}

		public String getEmail() {
			return email;
		}

		public String getSubject() {
			return subject;
		}

		public String getMessage() {
			return message;
		}

		public LocalDateTime getCreatedAt() {
			return createdAt;
		}

		public String getStatus() {
			return status;
		}

		public void setStatus(String status) {
			this.status = status;
		}
	}
}

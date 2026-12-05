package com.studio.ASP.serviceImpl;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.studio.ASP.controller.UserController;
import com.studio.ASP.entity.Admin;
import com.studio.ASP.entity.Booking;
import com.studio.ASP.entity.Decoration;
import com.studio.ASP.entity.Expenses;
import com.studio.ASP.entity.HomeCard;
import com.studio.ASP.entity.HomeServiceCard;
import com.studio.ASP.entity.Menus;
import com.studio.ASP.entity.Occasions;
import com.studio.ASP.entity.Payment;
import com.studio.ASP.entity.Theater;
import com.studio.ASP.entity.Time;
import com.studio.ASP.model.BookingDetails;
import com.studio.ASP.model.RequestModel;
import com.studio.ASP.model.ResponseModel;
import com.studio.ASP.repository.HomeCardRepo;
import com.studio.ASP.repository.HomeServiceCardRepo;
import com.studio.ASP.repository.MenusRepo;
import com.studio.ASP.repository.OccasionsRepo;
import com.studio.ASP.repository.PayementRepo;
import com.studio.ASP.repository.TheaterRepo;
import com.studio.ASP.repository.TimeRepo;
import com.studio.ASP.repository.AdminRepo;
import com.studio.ASP.repository.BookingRepo;
import com.studio.ASP.repository.DecorationRepo;
import com.studio.ASP.repository.ExpensesRepo;
import com.studio.ASP.services.UserService;
import com.studio.ASP.util.BookingUtil;

import jakarta.transaction.Transactional;

@Service
public class UserServiceImpl implements UserService {

	private static final Logger log = LoggerFactory.getLogger(UserController.class);
	private static final DateTimeFormatter INPUT_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
	private static final DateTimeFormatter OUTPUT_FORMATTER = DateTimeFormatter.ofPattern("hh:mm a");

	@Autowired
	private BookingRepo userRepo;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private TheaterRepo theaterRepo;

	@Autowired
	private TimeRepo timeRepo;

	@Autowired
	private MenusRepo menuRepo;

	@Autowired
	private HomeCardRepo homeCardRepo;

	@Autowired
	private HomeServiceCardRepo homeServiceCardRepo;

	@Autowired
	private BookingUtil bookingutil;

	@Autowired
	private OccasionsRepo occasionRepo;

	@Autowired
	private ExpensesRepo expensesRepo;

	@Autowired
	private DecorationRepo decorationRepo;

	@Autowired
	private PayementRepo paymentRepo;

	@Autowired
	private AdminRepo adminRepo;

	@Override
	public ResponseEntity<ResponseModel> saveUserDetails(RequestModel requestModel) {
		ResponseModel resp = new ResponseModel();
		try {

			Booking booking = userRepo.findByBookingId(requestModel.getId());
			booking.setName(requestModel.getBookingName());
			booking.setMobileNumber(requestModel.getMobileNumber());
			booking.setBasePeople(requestModel.getBasePeople());
			booking.setExtraPeople(requestModel.getExtraPeople());
			booking.setTotalAmount(requestModel.getTotalAmount());
			booking.setAddress(requestModel.getAddress());
			booking.setDateOfBirth(requestModel.getDateOfBirth());
			booking.setEmailId(requestModel.getEmailId());
			booking.setMode(requestModel.getMode());
			booking.setCreatedBy("USER");
			//  Save booking
			Booking savedBooking = userRepo.save(booking);
			log.info("Booking details saved successfully with ID: {}", savedBooking.getId());

			//  Save related expenses (Decoration + Extra Person if applicable)
			List<Expenses> expensesList = new ArrayList<>();
			
			// Conveience Fees
            if("offline".equalsIgnoreCase(requestModel.getMode()))
            {
                Expenses convenienceExtraExpense = new Expenses();
                convenienceExtraExpense.setBooking(savedBooking);
                convenienceExtraExpense.setName("ConvenienceExp");
                convenienceExtraExpense.setPrice("0");
                convenienceExtraExpense.setPriority("1");
                convenienceExtraExpense.setCreatedBy("USER");
                expensesList.add(convenienceExtraExpense);
            }else
            {
                Expenses convenienceExtraExpense = new Expenses();
                convenienceExtraExpense.setBooking(savedBooking);
                convenienceExtraExpense.setName("ConvenienceExp");
                convenienceExtraExpense.setPrice("26");
                convenienceExtraExpense.setPriority("1");
                convenienceExtraExpense.setCreatedBy("USER");
                expensesList.add(convenienceExtraExpense);
            }

			// Decoration Expense
			if (requestModel.getDecorationCharges() != null) {
				Expenses decorationExpense = new Expenses();
				decorationExpense.setBooking(savedBooking);
				decorationExpense.setName("Decoration");
				decorationExpense.setPrice(requestModel.getDecorationCharges());
				decorationExpense.setPriority("1");
				decorationExpense.setCreatedBy("USER");
				expensesList.add(decorationExpense);
			}else {
                Expenses decorationExpense = new Expenses();
                decorationExpense.setBooking(savedBooking);
                decorationExpense.setName("Decoration");
                decorationExpense.setPrice("0");
                decorationExpense.setPriority("1");
                decorationExpense.setCreatedBy("USER");
                expensesList.add(decorationExpense);
            }

			// Extra Person Expense (if applicable)
			if (requestModel.getExtraCharges() != null) {
				Expenses extraExpense = new Expenses();
				extraExpense.setBooking(savedBooking);
				extraExpense.setName("Extra Person");
				extraExpense.setPrice(requestModel.getExtraCharges());
				extraExpense.setPriority("1");
				extraExpense.setCreatedBy("USER");
				expensesList.add(extraExpense);
			}else {
                Expenses extraExpense = new Expenses();
                extraExpense.setBooking(savedBooking);
                extraExpense.setName("Extra Person");
                extraExpense.setPrice("0");
                extraExpense.setPriority("1");
                extraExpense.setCreatedBy("USER");
                expensesList.add(extraExpense);
            }

			//  Save all expenses in one go
			if (!expensesList.isEmpty()) {
				expensesRepo.saveAll(expensesList);
			}

			resp.setStatusCode(200);
			resp.setStatusMessage("Booking saved successfully");

		} catch (Exception e) {
			log.error("Exception in saveUserDetails: {}", e);
			resp.setStatusCode(500);
			resp.setStatusMessage("An error occurred while saveUserDetails details");
		}

		return ResponseEntity.ok(resp);
	}

	@Override
	public ResponseEntity<ResponseModel> getALLTheatersDetails(RequestModel requestModel) {
		ResponseModel resp = new ResponseModel();
		List<Theater> theaterList = new ArrayList<>();
        Booking bookedDate=null;
        String bookingDateStr=null;
		try {
			log.info("Start request data from user == {}", requestModel);
            if (!"demo".equalsIgnoreCase(requestModel.getDemo())) {
                bookedDate = userRepo.findByBookingId(requestModel.getBookingId());
                if(bookedDate == null)
                {
                    resp.setStatusCode(500);
                    resp.setStatusMessage("Booking Date is not there");
                    return  ResponseEntity.ok(resp);
                }
                bookingDateStr = bookedDate.getBookedDate();
            }
			LocalDate bookingDate = null;

			//  Validate booking date if provided
			if (bookingDateStr != null && !bookingDateStr.isEmpty()) {
				String regex = "^(0[1-9]|[12][0-9]|3[01])/(0[1-9]|1[0-2])/\\d{4}$";
				if (!Pattern.matches(regex, bookingDateStr)) {
					resp.setStatusCode(2001);
					resp.setStatusMessage("Booking date must be in DD/MM/YYYY format");
					return ResponseEntity.ok(resp);
				}
				DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
				bookingDate = LocalDate.parse(bookingDateStr, dateFormatter);
			}

            List<Theater> theaters = new ArrayList<>();
            List<Time> times = new ArrayList<>();
            if("demo".equalsIgnoreCase(requestModel.getDemo()))
            {
                theaters = theaterRepo.findByStatusAndLocation("1","BHIWANDI");
                times = timeRepo.findByStatusAndLocation("1","BHIWANDI");
            }else
            {
               theaters = theaterRepo.findByStatusAndLocation("1",bookedDate.getLocation());
               times = timeRepo.findByStatusAndLocation("1",bookedDate.getLocation());
            }
			List<String> allSlots24 = times.stream().map(t -> t.getStartTime() + " - " + t.getEndTime()).toList();
			List<String> allSlots12 = convertSlotsTo12HourFormat(allSlots24);

			List<Booking> bookedList = (bookingDateStr != null && !bookingDateStr.isEmpty())
					? userRepo.findByBookedDate(bookingDateStr)
					: new ArrayList<>();
			
			bookedList = bookedList.stream()
			        .filter(b -> List.of("1","2")
			        .contains(b.getBookingStatus()))
			        .collect(Collectors.toList());

			DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("h:mm a",Locale.ENGLISH);
			LocalDate today = LocalDate.now();
			LocalTime now = LocalTime.now();

			for (Theater theater : theaters) {
				Theater theaterObj = objectMapper.convertValue(theater, Theater.class);
				List<String> bookedSlots = new ArrayList<String>();
				List<String> bookedSlots12 = new ArrayList<String>();
				for (Booking booking : bookedList) {
					int theaterId = Integer.parseInt(booking.getTheaterId());
					if (theaterId == theater.getId()) {
						int timeId = Integer.parseInt(booking.getBookedTimeId());
						times.stream().filter(t -> t.getId() == timeId)
								.map(t -> t.getStartTime() + " - " + t.getEndTime()).forEach(bookedSlots::add);
					}

				}
                List<String> expiredSlots = new ArrayList<>();
                if (bookingDate != null && bookingDate.equals(today)) {
                    for (String slot : allSlots12) {
                        try {
                            String[] parts = slot.split("-");
                            if (parts.length == 2) {
                                String startTimeStr = parts[0].trim();
                                String endTimeStr = parts[1].trim();
                                LocalTime startTime = LocalTime.parse(
                                        startTimeStr.toUpperCase(),
                                        timeFormatter
                                );
                                LocalTime endTime = LocalTime.parse(
                                        endTimeStr.toUpperCase(),
                                        timeFormatter
                                );
                                // Skip midnight-crossing slots
                                if (endTime.isBefore(startTime)) {
                                    continue;
                                }
                                // Normal slot expiry check
                                if (now.isAfter(endTime)) {
                                    expiredSlots.add(slot);
                                }
                            } else {
                                log.info("Invalid slot format: {}", slot);
                            }
                        } catch (Exception e) {
                            log.info("Time parsing error for slot: {}", slot, e);
                        }
                    }
                }
				bookedSlots12 = convertSlotsTo12HourFormat(bookedSlots);
				theaterObj.setSlots(allSlots12);
				theaterObj.setBookedSlots(bookedSlots12);
				theaterObj.setExpiredSlots(expiredSlots);
				theaterList.add(theaterObj);
			}

			resp.setTheaters(theaterList);
			resp.setStatusCode(200);
			resp.setStatusMessage("Successfully fetched");
			log.info("Fetched theater details. Total: {}", theaterList.size());

			return ResponseEntity.ok(resp);

		} catch (Exception e) {
			log.info("Exception occurred in getALLTheatersDetails: ", e);
			resp.setStatusCode(500);
			resp.setStatusMessage("Failed to fetch theaters");
			return ResponseEntity.ok(resp);
		}
	}

	@Override
	public ResponseEntity<ResponseModel> getAllMenus() {
		// TODO Auto-generated method stub
		ResponseModel resp = new ResponseModel();
		try {

			log.info("start request data from getAllMenus == ");

			List<Menus> menus = menuRepo.findByStatus("1");
			menus.sort(Comparator.comparingInt(m -> Integer.parseInt(((Menus) m).getPriority())).reversed());
			resp.setStatusCode(200);
			resp.setStatusMessage("sucessfully fetched");
			resp.setMenus(menus);

			log.info("fetched the details of Menus == ");

		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			log.info("EXception occured in  getallmenus  == " + e.getMessage());
			resp.setStatusCode(500);
			resp.setStatusMessage("Failed to fetch the details");
			return ResponseEntity.ok(resp);
		}
		return ResponseEntity.ok(resp);
	}

	public ResponseEntity<ResponseModel> getHomeImages() {
		// TODO Auto-generated method stub
		ResponseModel resp = new ResponseModel();
		try {

			log.info("start request data from getHomeImages == ");

			List<HomeCard> homeImg = homeCardRepo.findByStatus("1");

			List<HomeCard> homeCardsWithBase64 = homeImg.stream().peek(card -> {
				if (card.getImagePath() != null) {
					card.setBase64Image(card.getImagePath()); // Add prefix for HTML img tag
				}
			}).collect(Collectors.toList());
			resp.setStatusCode(200);
			resp.setStatusMessage("sucessfully fetched");
			resp.setHomeCard(homeCardsWithBase64);

			log.info("fetched the details of homeImages == ");

		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			log.info("EXception occured in  getHomeImages  == " + e.getMessage());
			resp.setStatusCode(500);
			resp.setStatusMessage("Failed to Fetched home images");
			return ResponseEntity.ok(resp);
		}
		return ResponseEntity.ok(resp);
	}

	public ResponseEntity<ResponseModel> getHomeServiceCard() {
		// TODO Auto-generated method stub
		ResponseModel resp = new ResponseModel();
		try {

			log.info("start request data from getHomeServiceCard == ");

			List<HomeServiceCard> homeImg = homeServiceCardRepo.findByStatus("1");

			List<HomeServiceCard> homeCardsWithBase64 = homeImg.stream().peek(card -> {
				if (card.getImagePath() != null) {
					card.setBase64Image(card.getImagePath()); // Add prefix for HTML img tag
				}
			}).collect(Collectors.toList());
			resp.setStatusCode(200);
			resp.setStatusMessage("sucessfully fetched");
			resp.setHomeServiceCard(homeCardsWithBase64);

			log.info("fetched the details of getHomeServiceCard == ");

		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			log.info("EXception occured in  getHomeServiceCard  == " + e.getMessage());
			resp.setStatusCode(500);
			resp.setStatusMessage("Failed to fetched the details of getHomeServiceCard ==");
			return ResponseEntity.ok(resp);
		}
		return ResponseEntity.ok(resp);
	}

	public static boolean validateSlot(String slot, DateTimeFormatter formatter) {
		if (!slot.contains("-"))
			return false;
		String[] parts = slot.split("-");
		if (parts.length != 2)
			return false;

		String start = parts[0].trim();
		String end = parts[1].trim();

		// check if end contains AM or PM
		if (!end.toUpperCase().contains("AM") && !end.toUpperCase().contains("PM"))
			return false;

		try {
			// parse start and end times
			LocalTime.parse(start, formatter);
			LocalTime.parse(end, formatter);
		} catch (DateTimeParseException e) {
			return false;
		}

		return true;
	}

	public static List<String> convertSlotsTo12HourFormat(List<String> slots24) {
		return slots24.stream().map(slot -> {
			String[] times = slot.split(" - ");
			LocalTime start = LocalTime.parse(times[0], INPUT_FORMATTER);
			LocalTime end = LocalTime.parse(times[1], INPUT_FORMATTER);
			return start.format(OUTPUT_FORMATTER).toUpperCase() + " - " + end.format(OUTPUT_FORMATTER).toUpperCase();
		}).collect(Collectors.toList());
	}

    public static String convertSlotTo12HourFormat(LocalTime startTime, LocalTime endTime) {
        DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("hh:mm a");

        return startTime.format(outputFormatter).toUpperCase()
                + " - "
                + endTime.format(outputFormatter).toUpperCase();
    }

	public static String convertSlotTo24HourFormat(String slot12) {
        DateTimeFormatter INPUT_FORMATTER = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);
        DateTimeFormatter OUTPUT_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

        String[] times = slot12.split("\\s*-\\s*"); // handle spaces around dash
        LocalTime start = LocalTime.parse(times[0].trim(), INPUT_FORMATTER);
        LocalTime end = LocalTime.parse(times[1].trim(), INPUT_FORMATTER);

        return start.format(OUTPUT_FORMATTER) + " - " + end.format(OUTPUT_FORMATTER);
    }

	public Integer findMatchingTimeId(String hour24Format) {
		try {

			String[] parts = hour24Format.split("-");
			String startStr = parts[0].trim();
			String endStr = parts[1].trim();

			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
			LocalTime startTime = LocalTime.parse(startStr, formatter);
			LocalTime endTime = LocalTime.parse(endStr, formatter);

			// ✅ Fetch all records and match using Stream
			List<Time> timeList = timeRepo.findAll();

			Optional<Time> match = timeList.stream()
					.filter(t -> t.getStartTime().equals(startTime) && t.getEndTime().equals(endTime)).findFirst();

			return match.map(Time::getId).orElse(null);

		} catch (Exception e) {
			e.printStackTrace();
			log.info("Exceptions is occured == " + e.getMessage());
			return null;
		}
	}

	@Override
	public ResponseEntity<ResponseModel> saveOccasions(RequestModel requestModel) {
		ResponseModel resp = new ResponseModel();
        Booking existingBookingOpt=null;
		try {
			// Step 1: Find Occasion by title
			Occasions occasions = occasionRepo.findByTitle(requestModel.getOccasionName());
			if (occasions == null) {
				resp.setStatusCode(404);
				resp.setStatusMessage("Occasion not found with title: " + requestModel.getOccasionName());
				return ResponseEntity.ok(resp);
			}

			// Step 2: Fetch existing booking by ID
            existingBookingOpt = userRepo.findByBookingId(requestModel.getId());

			if (existingBookingOpt!=null) {
                existingBookingOpt.setOccasion(String.valueOf(occasions.getId()));
                existingBookingOpt.setNickName(requestModel.getNickName());
				userRepo.save(existingBookingOpt);
				resp.setStatusCode(200);
				resp.setStatusMessage("Booking updated successfully");
                return ResponseEntity.ok(resp);
			}else
            {
                resp.setStatusCode(500);
                resp.setStatusMessage("booking is not available ");
                return ResponseEntity.ok(resp);
            }

		} catch (Exception e) {
			e.printStackTrace();
			log.info("Errror Ocuured while saving occasion == "+e.getMessage());
			resp.setStatusCode(500);
			resp.setStatusMessage("Error occurred while saving occasion ");
			return ResponseEntity.ok(resp);
		}
	}

	@Override
	public ResponseEntity<ResponseModel> getOccasions() {
		// TODO Auto-generated method stub
		ResponseModel resp = new ResponseModel();
		try {
			List<Occasions> occasions = occasionRepo.findByStatus("1");
			occasions.sort(Comparator.comparingInt(m -> Integer.parseInt(((Occasions) m).getPriority())));
			resp.setStatusCode(200);
			resp.setStatusMessage("sucessfully fetched");
			resp.setOccasions(occasions);
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			resp.setStatusCode(500);
			resp.setStatusMessage("Failed to fetched the details of getOccasions ==");
			log.info("Exceptions is occured == " + e.getMessage());
			return ResponseEntity.ok(resp);
		}
		return ResponseEntity.ok(resp);
	}

	@Override
	public ResponseEntity<ResponseModel> getDecoration(RequestModel requestModel) {
		ResponseModel resp = new ResponseModel();
		try {
            String location = userRepo.findLocationById(requestModel.getId());
			List<Decoration> allDecorations = decorationRepo.findByStatusAndLocation("1",location);

			// Sort by priority (ascending order)
			allDecorations.sort(Comparator.comparingInt(d -> Integer.parseInt(d.getPriority())));

			// Group child decorations by parent
			Map<String, List<Decoration>> byParent = allDecorations.stream().filter(d -> d.getParent() != null)
					.collect(Collectors.groupingBy(Decoration::getParent));

			// Find main (parent) decorations
			List<Decoration> mainDecorations = allDecorations.stream().filter(d -> d.getParent() == null)
					.collect(Collectors.toList());

			// Build final response list
			List<Map<String, Object>> responseList = new ArrayList<>();

			for (Decoration parent : mainDecorations) {
				Map<String, Object> parentMap = new HashMap<>();
				parentMap.put("id", parent.getId());
				parentMap.put("title", parent.getName());

				List<Map<String, Object>> childList = new ArrayList<>();

				List<Decoration> childItems = byParent.getOrDefault(String.valueOf(parent.getId()), new ArrayList<>());

				for (Decoration child : childItems) {
					Map<String, Object> item = new HashMap<>();
					item.put("id", child.getId());
					item.put("title", child.getName());
					item.put("price", child.getPrice());
					item.put("image",
							child.getImage() != null ? Base64.getEncoder().encodeToString(child.getImage()) : null);
					childList.add(item);
				}

				parentMap.put("items", childList);
				responseList.add(parentMap);
			}

			// Prepare Response
			resp.setStatusCode(200);
			resp.setStatusMessage("Successfully fetched decorations");
			resp.setDecoration(responseList);

			return ResponseEntity.ok(resp);

		} catch (Exception e) {
			e.printStackTrace();
			log.info("Exception occurred while fetching decorations == {}", e.getMessage());
			resp.setStatusCode(500);
			resp.setStatusMessage("Error: fetching decorations ");
			return ResponseEntity.internalServerError().body(resp);
		}
	}

	@Override
	@Transactional
	public ResponseEntity<ResponseModel> saveDecoration(RequestModel requestModel) {
		ResponseModel resp = new ResponseModel();
		List<Expenses> allExpenses = new ArrayList<>();
		Long price = 0L;
        Long totalExpenses =0L;
        Booking existingBookingOpt=null;
		try {
            existingBookingOpt = userRepo.findByBookingId(requestModel.getId());

			if (existingBookingOpt == null) {
				resp.setStatusCode(404);
				resp.setStatusMessage("Booking not found with ID: " + requestModel.getId());
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body(resp);
			}

			expensesRepo.deleteByBooking_Id(existingBookingOpt.getId());
			Expenses convenienceExtraExpense = new Expenses();
			convenienceExtraExpense.setBooking(existingBookingOpt);
			convenienceExtraExpense.setName("Convenience Expenses");
			convenienceExtraExpense.setPrice("26");
			convenienceExtraExpense.setPriority("1");
			convenienceExtraExpense.setCreatedBy("USER");
			allExpenses.add(convenienceExtraExpense);

			for (Decoration dec : requestModel.getDecorations()) {

				Expenses alreadyExp = expensesRepo.findByNameAndBooking_Id(dec.getName(), existingBookingOpt.getId());
				if (alreadyExp == null) {
					Expenses expenses = new Expenses(); // create new object each time
					expenses.setBooking(existingBookingOpt);
					expenses.setName(dec.getName());
					expenses.setPrice(dec.getPrice());
					expenses.setPriority("1");
					expenses.setCreatedBy("SYSTEM"); // or requestModel.getUser() if available
					allExpenses.add(expenses);
				}
			}

			if (!allExpenses.isEmpty()) {
				expensesRepo.saveAll(allExpenses);
				resp.setStatusMessage("Decorations saved successfully");
			} else {
				resp.setStatusMessage("No new decorations to save (all already exist)");
			}
             totalExpenses = allExpenses.stream()
                    .filter(expense -> expense.getPrice() != null && !expense.getPrice().isEmpty())
                    .mapToLong(expense -> Long.parseLong(expense.getPrice()))
                    .sum();
            existingBookingOpt.setTotalAmount(String.valueOf(totalExpenses));
            userRepo.save(existingBookingOpt);
			resp.setStatusCode(200);
			return ResponseEntity.ok(resp);

		} catch (Exception e) {
			log.info("Exception occurred while saving decorations == "+e);
			resp.setStatusCode(500);
			resp.setStatusMessage("Error: while saving decorations ");
			return ResponseEntity.internalServerError().body(resp);
		}
	}

	@Override
	public ResponseEntity<ResponseModel> getBookingDetails(RequestModel requestModel) {
		ResponseModel resp = new ResponseModel();
		BookingDetails bookedDetails = new BookingDetails();

		try {
			// ✅ Validate ID
			if (requestModel.getId() == null || requestModel.getId().isEmpty()) {
				resp.setStatusCode(400);
				resp.setStatusMessage("Booking ID is required.");
				return ResponseEntity.badRequest().body(resp);
			}

			// ✅ Fetch booking
            Booking existingBookingOpt= null;
            existingBookingOpt = userRepo.findByBookingId(requestModel.getId());
			if (existingBookingOpt==null) {
				resp.setStatusCode(404);
				resp.setStatusMessage("Booking not found with ID: " + requestModel.getId());
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body(resp);
			}

			// ✅ Fetch expenses and calculate total
			List<Expenses> expenses = expensesRepo.findByBooking(existingBookingOpt);
			double totalExpenses = expenses.stream().filter(e -> e.getPrice() != null && !e.getPrice().isEmpty())
					.mapToDouble(e -> Double.parseDouble(e.getPrice())).sum();

			double totalPrice = totalExpenses;
            existingBookingOpt.setTotalAmount(String.valueOf(totalPrice));

			// ✅ Fetch theater and time details
                Optional<Theater> theaterOpt = theaterRepo.findById(Integer.parseInt(existingBookingOpt.getTheaterId()));
			Optional<Time> timeOpt = timeRepo.findById(Integer.parseInt(existingBookingOpt.getBookedTimeId()));
			Optional<Occasions> occasions = occasionRepo.findById(Long.parseLong(existingBookingOpt.getOccasion()));

			if (theaterOpt.isEmpty() || timeOpt.isEmpty()) {
				resp.setStatusCode(404);
				resp.setStatusMessage("Theater or Time details not found.");
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body(resp);
			}

			Theater theater = theaterOpt.get();
			Time time = timeOpt.get();

			// ✅ Format time to 12-hour format
			LocalTime startTime = time.getStartTime();
			LocalTime endTime = time.getEndTime();
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a");
			String formattedTime = startTime.format(formatter) + " - " + endTime.format(formatter);

			// ✅ Calculate balance (example logic, adjust as needed)
			double advance = 1026.0;
			double balance = totalPrice - advance;
			if (balance < 0)
				balance = 0; // avoid negative balance

			// ✅ Set booking details
			bookedDetails.setBookingId(existingBookingOpt.getBookingId());
			bookedDetails.setBookingName(existingBookingOpt.getName());
			bookedDetails.setBookedDate(existingBookingOpt.getBookedDate());
			bookedDetails.setBookedTheater(theater.getName());
			bookedDetails.setBookedTime(formattedTime);
			bookedDetails.setBookedNickName(existingBookingOpt.getNickName());
			bookedDetails.setBookedTotalAmount(String.valueOf(totalPrice));
			bookedDetails.setAdvanceAmount(String.valueOf(advance));
			bookedDetails.setBookedBalanceAmount(String.valueOf(balance));
			bookedDetails.setBookedOccasions(occasions.get().getTitle());

			// ✅ Build response
			resp.setBookedDetails(bookedDetails);
			resp.setBookedExpenses(expenses);
			resp.setStatusCode(200);
			resp.setStatusMessage("Booking details fetched successfully.");

			return ResponseEntity.ok(resp);

		} catch (Exception e) {
			e.printStackTrace();
			log.info("Exception occurred while fetching booking details == {}", e.getMessage());
			resp.setStatusCode(500);
			resp.setStatusMessage("Error: fetching booking details ");
			return ResponseEntity.internalServerError().body(resp);
		}
	}

	@Override
	public ResponseEntity<ResponseModel> uploadPaymentProof(RequestModel requestModel) {
		// TODO Auto-generated method stub
		ResponseModel resp = new ResponseModel();
		try {

			Payment pay = new Payment();
			pay.setBookingId(requestModel.getBookingId());
			pay.setTotalAmount(requestModel.getTotalAmount());
			pay.setAdvanceAmount(requestModel.getAdvanceAmount());
			pay.setBalanceAmount(requestModel.getBalancedAmount());

			byte[] file = requestModel.getFile().getBytes();
			pay.setFile(file);
			pay.setFileName(requestModel.getFile().getOriginalFilename());
			Payment payment = paymentRepo.save(pay);
			Booking existingBookingOpt = userRepo.findByBookingId(requestModel.getBookingId());
			if (existingBookingOpt != null) {
				existingBookingOpt.setTotalAmount(requestModel.getTotalAmount());
				userRepo.save(existingBookingOpt);
			}
			resp.setStatusCode(200);
			resp.setStatusMessage("Booking details fetched successfully.");

		} catch (Exception e) {
			e.printStackTrace();
			log.info("Exception occurred while fetching booking details == {}", e.getMessage());
			resp.setStatusCode(500);
			resp.setStatusMessage("Error: while fetching booking details ");
			return ResponseEntity.internalServerError().body(resp);

		}
		return ResponseEntity.ok(resp);
	}

	@Override
	public ResponseEntity<ResponseModel> adminLogin(RequestModel requestModel) {
		// TODO Auto-generated method stub
		ResponseModel resp = new ResponseModel();
		try {

			List<Admin> adminDetails = adminRepo.findByEmailId(requestModel.getEmail());
			if (adminDetails.size() > 0) {
				if (requestModel.getPassword().equalsIgnoreCase(adminDetails.get(0).getPassword())) {
                    resp.setKeyCode(generateHash(requestModel.getPassword()));
					resp.setStatusCode(200);
					resp.setStatusMessage("SuccessFully login.");
                    Admin adminKeyCode = adminDetails.get(0);
                    adminKeyCode.setHashCode(resp.getKeyCode());
                    adminRepo.save(adminKeyCode);
				}
			} else {
				resp.setStatusCode(500);
				resp.setStatusMessage("invalid creditionals");
			}

		} catch (Exception e) {
			e.printStackTrace();
			log.info("Exception occurred while adminLogin  == {}", e.getMessage());
			resp.setStatusCode(500);
			resp.setStatusMessage("Error:  occurred while adminLogin ");
			return ResponseEntity.internalServerError().body(resp);
		}
		return ResponseEntity.ok(resp);
	}

	@Override
	public ResponseEntity<ResponseModel> bookDetails(RequestModel requestModel) {
	    ResponseModel resp = new ResponseModel();
	    try {
//            List<Booking> filtered = userRepo.findAll(Sort.by(Sort.Direction.DESC,"id"));
            List<Booking> bookings = new ArrayList<>();
            List<Admin> admins = adminRepo.findByHashCode(requestModel.getHashCode());
            if(admins.size() != 1)
            {
                resp.setStatusCode(402);
                resp.setStatusMessage("Invalid Admin");
                return ResponseEntity.ok(resp);
            }
            boolean hasHashcode = Optional.ofNullable(admins.get(0).getHashCode())
                    .filter(s -> !s.trim().isEmpty())
                    .filter(s -> s.equals(requestModel.getHashCode()))
                    .isPresent();

            if (!hasHashcode) {
                resp.setStatusCode(401);
                resp.setStatusMessage("Hashcode is missing.");
                return ResponseEntity.ok(resp);
            }

            if("ADMIN".equalsIgnoreCase(admins.get(0).getRole()))
            {
                if("BHIWANDI".equalsIgnoreCase(admins.get(0).getLocation()))
                {
                    List<String> theaterID = List.of("1","2");
                    String today = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

                    bookings = userRepo.findByTheaterIdInOrderByCreatedDateDesc(theaterID);

//                    bookings = bookings.stream()
//                            .filter(booking -> "1".equals(booking.getBookingStatus()))
//                            .sorted(
//                                    Comparator.comparing(
//                                            Booking::getCreatedDate,
//                                            Comparator.nullsLast(Comparator.reverseOrder())
//                                    )
//                            )
//                            .toList();
                }else if("JAIPUR".equalsIgnoreCase(admins.get(0).getLocation()))
                {
                    List<String> theaterID = List.of("3","4");
                    String today = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

                    bookings = userRepo.findByTheaterIdInOrderByCreatedDateDesc(theaterID);

//                    bookings = bookings.stream()
//                            .filter(booking -> "1".equals(booking.getBookingStatus()))
//                            .sorted(
//                                    Comparator.comparing(
//                                            Booking::getCreatedDate,
//                                            Comparator.nullsLast(Comparator.naturalOrder())
//                                    )
//                            )
//                            .toList();
                }
            }else
            {
                if("SUPERADMIN".equalsIgnoreCase(admins.get(0).getRole()))
                {
                    List<String> theaterID = List.of("1","3","3","4");
                    bookings = userRepo.findAll(Sort.by(Sort.Direction.DESC, "id"))
                            .stream()
                            .filter(booking -> theaterID.contains(booking.getTheaterId()))
                            .toList();
                }
            }
	        List<Map<String, Object>> bookingList = new ArrayList<>();
	        for (Booking booking : bookings) {
	            Map<String, Object> bookingMap = new HashMap<>();

	            bookingMap.put("id", booking.getBookingId());
	            bookingMap.put("name", booking.getName());
	            bookingMap.put("date", booking.getBookedDate());
	            bookingMap.put("status", booking.getBookingStatus());
	            bookingMap.put("phone", booking.getMobileNumber());
	            bookingMap.put("nickName", booking.getNickName());
	            bookingMap.put("mode",booking.getMode());
                bookingMap.put("address",booking.getAddress());
                bookingMap.put("Location",booking.getLocation());
                String createdDate = formatDate(booking.getCreatedDate());
                bookingMap.put("createdDate",createdDate);
                Optional<Time> time = Optional.empty();
                if (booking != null && booking.getBookedTimeId() != null) {
                    time = timeRepo.findById(Integer.parseInt(booking.getBookedTimeId()));
                }
                String bookedTime = convertSlotTo12HourFormat(time.get().getStartTime(),time.get().getEndTime());
                bookingMap.put("bookingTime",bookedTime);
                bookingMap.put("person",booking.getBasePeople());
                bookingMap.put("extraPerson",booking.getExtraPeople());

	            //  Handle Theater (safe parsing)
	            String theaterIdStr = booking.getTheaterId();
	            if (theaterIdStr != null && !theaterIdStr.trim().isEmpty()) {
	                try {
	                    int theaterId = Integer.parseInt(theaterIdStr);
	                    Optional<Theater> theaterOpt = theaterRepo.findById(theaterId);
	                    bookingMap.put("Theater", theaterOpt.map(Theater::getName).orElse(null));
	                } catch (NumberFormatException ex) {
	                    log.warn("Invalid theaterId format for bookingId {}: {}", booking.getBookingId(), theaterIdStr);
	                    bookingMap.put("Theater", null);
	                }
	            } else {
	                bookingMap.put("Theater", null);
	            }

	            // ✅ Handle Occasion (safe parsing)
	            String occasionIdStr = booking.getOccasion();
	            if (occasionIdStr != null && !occasionIdStr.trim().isEmpty()) {
	                try {
	                    long occasionId = Long.parseLong(occasionIdStr);
	                    Optional<Occasions> occasionOpt = occasionRepo.findById(occasionId);
	                    bookingMap.put("occasion", occasionOpt.map(Occasions::getTitle).orElse(null));
	                } catch (NumberFormatException ex) {
	                    log.warn("Invalid occasionId format for bookingId {}: {}", booking.getBookingId(), occasionIdStr);
	                    bookingMap.put("occasion", null);
	                }
	            } else {
	                bookingMap.put("occasion", null);
	            }

	            // ✅ Handle payment proof image
	            List<Payment> paymentList = paymentRepo.findByBookingId(booking.getBookingId());
	            if (paymentList.size() > 0) {
//	                byte[] image = paymentList.get(0).getFile();
//	                String base64Image = Base64.getEncoder().encodeToString(image);
//	                bookingMap.put("image", "data:image/jpeg;base64," + base64Image);
	            	bookingMap.put("image", null);
	                bookingMap.put("amount", "₹" + paymentList.get(0).getTotalAmount());
		            bookingMap.put("advanceAmount","₹"+paymentList.get(0).getAdvanceAmount());
		            bookingMap.put("balanceAmount","₹"+paymentList.get(0).getBalanceAmount());
	            } else {
	                bookingMap.put("image", null);
	                bookingMap.put("amount", "₹" + "0");
		            bookingMap.put("advanceAmount","₹"+"0");
		            bookingMap.put("balanceAmount","₹"+"0");
	            }
	            
	            
	            // ✅ Fetch and format expenses
	            List<Expenses> expensesList = expensesRepo.findByBooking(booking);
	            List<Map<String, String>> payments = new ArrayList<>();

	            for (Expenses exp : expensesList) {
	                Map<String, String> expMap = new HashMap<>();
	                expMap.put("name", exp.getName());
	                expMap.put("price", "₹" + exp.getPrice());
	                payments.add(expMap);
	            }

	            bookingMap.put("payments", payments);
	            bookingList.add(bookingMap);
	        }

	        // ✅ Build Response
	        resp.setStatusCode(200);
	        resp.setStatusMessage("Bookings fetched successfully");
	        resp.setAdminBookingPendingDetails(bookingList);
	        return ResponseEntity.ok(resp);

	    } catch (Exception e) {
	        e.printStackTrace();
	        log.error("Exception occurred while fetching bookDetails == {}", e.getMessage());
	        resp.setStatusCode(500);
	        resp.setStatusMessage("Error: while fetching bookDetails == {} ");
	        return ResponseEntity.internalServerError().body(resp);
	    }
	}

	@Override
	public ResponseEntity<ResponseModel> updateBookedDetailsStatus(RequestModel requestModel) {

	    ResponseModel resp = new ResponseModel();
	    try {
	        Booking bookings = userRepo.findByBookingId(requestModel.getBookingId());
	        if(bookings != null)
	        {
	        	bookings.setBookingStatus(requestModel.getStatus());
	        	userRepo.save(bookings);
	        	resp.setStatusCode(200);
		        resp.setStatusMessage("Updated Successfully");
		        return ResponseEntity.ok(resp);
	        	
	        }else
	        {
	        	resp.setStatusCode(500);
		        resp.setStatusMessage("not updated successfully ");
		        return ResponseEntity.ok(resp);
	        }
	
	    } catch (Exception e) {
	        e.printStackTrace();
	        log.error("Exception occurred while fetching bookDetails == {}", e.getMessage());
	        resp.setStatusCode(500);
	        resp.setStatusMessage("Error: while fetching bookDetails ");
	        return ResponseEntity.internalServerError().body(resp);
	    }
	
	}

	@Override
	public ResponseEntity<ResponseModel> updateBookedDetailsOfflineStatus(RequestModel requestModel) {
		// TODO Auto-generated method stub
		ResponseModel resp = new ResponseModel();
		try {
	        Booking bookings = userRepo.findByBookingId(requestModel.getBookingId());
	        if(bookings != null)
	        {
	        	bookings.setBookingStatus("1");
	        	bookings.setMode("Offline");
	        	userRepo.save(bookings);
		        Payment pay = new Payment();
		        pay.setBookingId(requestModel.getBookingId());
		        pay.setAdvanceAmount(requestModel.getAdvanceAmount()+".0");
		        pay.setBalanceAmount(requestModel.getBalancedAmount()+".0");
		        pay.setTotalAmount(requestModel.getTotalAmount()+".0");
		        paymentRepo.save(pay);
		        resp.setStatusCode(200);
		        resp.setStatusMessage("Updated Successfully");
		        return ResponseEntity.ok(resp);
	        }else
	        {
	        	resp.setStatusCode(500);
		        resp.setStatusMessage("not updated successfully ");
		        return ResponseEntity.ok(resp);
	        }
			
			
		} catch (Exception e) {
			// TODO: handle exception
			log.info("== Exception is occured updateBookedDetailsOfflineStatus ==== "+e.getMessage());
			 resp.setStatusCode(500);
		     resp.setStatusMessage("Error: while fetching bookDetails");
		}
		return null;
	}

    @Override
    public ResponseEntity<ResponseModel> saveBookingDate(RequestModel requestModel) {
        ResponseModel resp = new ResponseModel();
        String bookingId = bookingutil.generateBookingId();
       try {
           Booking book = new Booking();
           book.setBookedDate(requestModel.getBookingDate());
           book.setLocation(requestModel.getLocation());
           book.setBookingId(bookingId);
           book.setBookingStatus("0");
           book.setCreatedDate(LocalDateTime.now());
           Booking booking = userRepo.save(book);
           resp.setBookingId(bookingId);
           resp.setStatusCode(200);
           resp.setStatusMessage("Booking Date is Saved ");
       } catch (Exception e) {
           log.info("Exception is occured == "+e);
           resp.setStatusCode(500);
           resp.setStatusMessage("Booking Date is not Saved ");
           return ResponseEntity.internalServerError().body(resp);
       }
        return ResponseEntity.ok(resp);
    }

    @Override
    public ResponseEntity<ResponseModel> saveTheatre(RequestModel requestModel) {
        ResponseModel resp = new ResponseModel();
        try {
            Booking booking = userRepo.findByBookingId(requestModel.getBookingId());
            List<String> bookedlist = List.of("1","2");
            List<Booking> alreadyBooked = userRepo.findByBookedDateAndBookedTimeIdAndBookingStatusIn(booking.getBookedDate(),booking.getBookedTimeId(),bookedlist);
            if(!alreadyBooked.isEmpty())
            {
                resp.setStatusCode(404);
                resp.setStatusMessage("Booking is already in progress");
            }
            String hour24Format = convertSlotTo24HourFormat(requestModel.getSlot());
            int timeId = findMatchingTimeId(hour24Format);
            booking.setBookedTimeId(String.valueOf(timeId));
            booking.setTheaterId(requestModel.getTheaterId());
            booking.setBookingStatus("2");
            userRepo.save(booking);
            resp.setStatusCode(200);
            resp.setStatusMessage("Saved your slot");
        } catch (Exception e) {
            resp.setStatusCode(500);
            resp.setStatusMessage("Failed to save slot");
            log.info("Exception is occured == "+e);
            return  ResponseEntity.internalServerError().body(resp);
        }
        return ResponseEntity.ok(resp);
    }

    public static String generateHash(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    value.getBytes(StandardCharsets.UTF_8)
            );

            StringBuilder hexString = new StringBuilder();

            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }

            return hexString.toString();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static String formatDate(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "";
        }

        return dateTime.format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy")
        );
    }
}

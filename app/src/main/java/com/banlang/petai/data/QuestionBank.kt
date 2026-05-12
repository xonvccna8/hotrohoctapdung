package com.banlang.petai.data

import com.banlang.petai.models.Difficulty
import com.banlang.petai.models.Question
import com.banlang.petai.models.Subject

object QuestionBank {
    val questions = listOf(
        Question(1, Subject.MATH, "ƯCLN của 12 và 18?", listOf("6", "12", "18"), 0, Difficulty.EASY, "🔢", "Ước chung lớn nhất là 6."),
        Question(2, Subject.MATH, "1/2 + 1/3 = ?", listOf("2/5", "5/6", "1/6"), 1, Difficulty.MEDIUM, "➕", "Quy đồng mẫu số là 6."),
        Question(3, Subject.MATH, "Số nào chia hết cho 3?", listOf("124", "125", "126"), 2, Difficulty.EASY, "3️⃣", "1 + 2 + 6 = 9."),
        Question(4, Subject.MATH, "Góc vuông bằng?", listOf("60°", "90°", "120°"), 1, Difficulty.EASY, "📐", "Góc vuông bằng 90°."),
        Question(5, Subject.MATH, "Chu vi HCN 4m, 3m?", listOf("7m", "12m", "14m"), 2, Difficulty.MEDIUM, "▭", "Chu vi là (4 + 3) x 2."),

        Question(101, Subject.LITERATURE, "Sơn Tinh, Thủy Tinh là?", listOf("truyền thuyết", "truyện cười", "thơ"), 0, Difficulty.EASY, "📖", "Đây là truyền thuyết."),
        Question(102, Subject.LITERATURE, "Người kể xưng “tôi” là?", listOf("ngôi 1", "ngôi 2", "ngôi 3"), 0, Difficulty.EASY, "👤", "Xưng tôi là ngôi thứ nhất."),
        Question(103, Subject.LITERATURE, "Từ nào là từ láy?", listOf("lom khom", "bàn ghế", "học sinh"), 0, Difficulty.MEDIUM, "🔁", "Lom khom là từ láy."),
        Question(104, Subject.LITERATURE, "Chủ ngữ trả lời?", listOf("Ai?", "Khi nào?", "Ở đâu?"), 0, Difficulty.EASY, "✏️", "Chủ ngữ thường trả lời Ai?"),
        Question(105, Subject.LITERATURE, "Nhân vật chính Dế Mèn?", listOf("Dế Mèn", "Sơn Tinh", "Thánh Gióng"), 0, Difficulty.MEDIUM, "🦗", "Dế Mèn là nhân vật chính."),

        Question(201, Subject.ENGLISH, "I ___ a student.", listOf("am", "is", "are"), 0, Difficulty.EASY, "A", "I đi với am."),
        Question(202, Subject.ENGLISH, "She ___ breakfast.", listOf("have", "has", "do"), 1, Difficulty.MEDIUM, "🍚", "She đi với has."),
        Question(203, Subject.ENGLISH, "There ___ two books.", listOf("is", "are", "am"), 1, Difficulty.MEDIUM, "📚", "Two books là số nhiều."),
        Question(204, Subject.ENGLISH, "“Monday” nghĩa là?", listOf("Thứ hai", "Thứ ba", "Chủ nhật"), 0, Difficulty.EASY, "📅", "Monday là thứ hai."),
        Question(205, Subject.ENGLISH, "School bag là gì?", listOf("cặp sách", "bút chì", "lớp học"), 0, Difficulty.EASY, "🎒", "School bag là cặp sách."),

        Question(301, Subject.SCIENCE, "Đơn vị nhỏ nhất của cơ thể?", listOf("tế bào", "lá cây", "hòn đá"), 0, Difficulty.EASY, "🔬", "Cơ thể sống gồm tế bào."),
        Question(302, Subject.SCIENCE, "Đo nhiệt độ dùng?", listOf("nhiệt kế", "thước", "la bàn"), 0, Difficulty.EASY, "🌡️", "Nhiệt kế đo nhiệt độ."),
        Question(303, Subject.SCIENCE, "Rắn sang lỏng gọi là?", listOf("bay hơi", "nóng chảy", "đông đặc"), 1, Difficulty.MEDIUM, "🧊", "Nóng chảy là rắn sang lỏng."),
        Question(304, Subject.SCIENCE, "Lực có thể làm vật?", listOf("đổi chuyển động", "biến mất", "thành nước"), 0, Difficulty.MEDIUM, "💪", "Lực làm vật đổi chuyển động."),
        Question(305, Subject.SCIENCE, "Cây quang hợp cần?", listOf("ánh sáng", "khói bụi", "nhựa"), 0, Difficulty.EASY, "☀️", "Cây cần ánh sáng."),

        Question(401, Subject.HISTORY_GEOGRAPHY, "Nhà nước đầu tiên của ta?", listOf("Văn Lang", "Đại Việt", "Chăm-pa"), 0, Difficulty.MEDIUM, "🏺", "Văn Lang là nhà nước đầu tiên."),
        Question(402, Subject.HISTORY_GEOGRAPHY, "Bắc trên bản đồ thường ở?", listOf("trên", "dưới", "trái"), 0, Difficulty.EASY, "🧭", "Phía trên thường là Bắc."),
        Question(403, Subject.HISTORY_GEOGRAPHY, "Tỉ lệ bản đồ cho biết?", listOf("mức thu nhỏ", "màu núi", "tên sông"), 0, Difficulty.MEDIUM, "🗺️", "Tỉ lệ cho biết mức thu nhỏ."),
        Question(404, Subject.HISTORY_GEOGRAPHY, "Trái Đất có dạng?", listOf("cầu", "vuông", "tam giác"), 0, Difficulty.EASY, "🌍", "Trái Đất gần dạng cầu."),
        Question(405, Subject.HISTORY_GEOGRAPHY, "Người tối cổ dùng công cụ?", listOf("đá", "máy tính", "ô tô"), 0, Difficulty.EASY, "🪨", "Công cụ đá có từ rất sớm."),

        Question(501, Subject.CIVIC, "Siêng năng là?", listOf("chăm chỉ", "lười biếng", "bỏ cuộc"), 0, Difficulty.EASY, "🌱", "Siêng năng là chăm chỉ."),
        Question(502, Subject.CIVIC, "Tôn trọng sự thật là?", listOf("nói thật", "nói dối", "che giấu"), 0, Difficulty.EASY, "✅", "Nói thật là tôn trọng sự thật."),
        Question(503, Subject.CIVIC, "Tự lập là?", listOf("tự làm việc phù hợp", "ỷ lại", "bỏ học"), 0, Difficulty.MEDIUM, "🎒", "Tự lập là tự làm được việc."),
        Question(504, Subject.CIVIC, "Yêu thương con người là?", listOf("giúp bạn", "trêu bạn", "mặc kệ"), 0, Difficulty.EASY, "❤️", "Giúp bạn là yêu thương."),
        Question(505, Subject.CIVIC, "Kiên trì là?", listOf("cố gắng tiếp", "dừng ngay", "nói dối"), 0, Difficulty.MEDIUM, "💪", "Kiên trì là không bỏ cuộc."),

        Question(601, Subject.INFORMATICS, "Thông tin trong máy gọi là?", listOf("dữ liệu", "cây", "nước"), 0, Difficulty.MEDIUM, "💾", "Dữ liệu được lưu trong máy."),
        Question(602, Subject.INFORMATICS, "Thiết bị nhập là?", listOf("bàn phím", "màn hình", "loa"), 0, Difficulty.EASY, "⌨️", "Bàn phím nhập dữ liệu."),
        Question(603, Subject.INFORMATICS, "Tệp tin nằm trong?", listOf("thư mục", "cái bát", "quyển vở"), 0, Difficulty.EASY, "📁", "Thư mục chứa tệp tin."),
        Question(604, Subject.INFORMATICS, "Mật khẩu mạnh nên có?", listOf("chữ, số, kí hiệu", "tên mình", "123456"), 0, Difficulty.MEDIUM, "🔒", "Mật khẩu cần khó đoán."),
        Question(605, Subject.INFORMATICS, "Internet giúp ta?", listOf("trao đổi thông tin", "nấu cơm", "gấp chăn"), 0, Difficulty.EASY, "🌐", "Internet giúp kết nối thông tin."),

        Question(701, Subject.TECHNOLOGY, "Nhà ở giúp ta?", listOf("che mưa nắng", "đi lại", "bay lên"), 0, Difficulty.EASY, "🏠", "Nhà ở bảo vệ con người."),
        Question(702, Subject.TECHNOLOGY, "Dùng điện an toàn là?", listOf("không sờ dây hở", "tay ướt chạm ổ", "kéo dây điện"), 0, Difficulty.EASY, "⚡", "Không sờ dây điện hở."),
        Question(703, Subject.TECHNOLOGY, "Thực phẩm nên bảo quản?", listOf("đúng cách", "để bẩn", "phơi mưa"), 0, Difficulty.EASY, "🥬", "Bảo quản đúng để an toàn."),
        Question(704, Subject.TECHNOLOGY, "Trang phục mùa lạnh?", listOf("áo ấm", "áo mỏng", "đồ bơi"), 0, Difficulty.MEDIUM, "🧥", "Trời lạnh cần áo ấm."),
        Question(705, Subject.TECHNOLOGY, "Đèn LED dùng để?", listOf("chiếu sáng", "đựng nước", "cắt rau"), 0, Difficulty.MEDIUM, "💡", "Đèn giúp chiếu sáng."),

        Question(801, Subject.PE, "Trước khi tập cần?", listOf("khởi động", "ngủ", "ăn no"), 0, Difficulty.EASY, "🤸", "Khởi động giúp an toàn."),
        Question(802, Subject.PE, "Khi chạy cần thở?", listOf("đều", "nín thở", "la to"), 0, Difficulty.EASY, "🏃", "Thở đều khi vận động."),
        Question(803, Subject.PE, "Tập thể dục giúp?", listOf("khỏe hơn", "ốm hơn", "mệt mãi"), 0, Difficulty.EASY, "💪", "Vận động giúp khỏe hơn."),
        Question(804, Subject.PE, "Bị đau khi tập thì?", listOf("báo thầy cô", "cố chịu", "chạy tiếp"), 0, Difficulty.MEDIUM, "🧑‍🏫", "Báo để được hỗ trợ."),
        Question(805, Subject.PE, "Uống nước khi tập nên?", listOf("từng ngụm", "uống quá nhiều", "không uống"), 0, Difficulty.MEDIUM, "💧", "Uống từng ngụm nhỏ."),

        Question(901, Subject.MUSIC, "Khuông nhạc có mấy dòng?", listOf("5", "4", "6"), 0, Difficulty.MEDIUM, "🎼", "Khuông nhạc có 5 dòng."),
        Question(902, Subject.MUSIC, "Nhịp 2/4 có mấy phách?", listOf("2", "3", "4"), 0, Difficulty.MEDIUM, "🥁", "Nhịp 2/4 có 2 phách."),
        Question(903, Subject.MUSIC, "Trống là nhạc cụ?", listOf("gõ", "thổi", "kéo"), 0, Difficulty.EASY, "🥁", "Trống là nhạc cụ gõ."),
        Question(904, Subject.MUSIC, "Khóa Son đặt ở?", listOf("đầu khuông", "cuối bài", "giữa lời"), 0, Difficulty.EASY, "🎵", "Khóa Son đặt đầu khuông."),
        Question(905, Subject.MUSIC, "Dân ca là nhạc?", listOf("dân gian", "nước ngoài", "máy móc"), 0, Difficulty.EASY, "🎤", "Dân ca thuộc dân gian."),

        Question(1001, Subject.ART, "Ba màu cơ bản là?", listOf("đỏ vàng lam", "đen trắng xám", "cam tím nâu"), 0, Difficulty.MEDIUM, "🎨", "Đỏ, vàng, lam là màu cơ bản."),
        Question(1002, Subject.ART, "Màu nóng gồm?", listOf("đỏ cam vàng", "xanh lam", "xanh lá"), 0, Difficulty.EASY, "🔥", "Đỏ, cam, vàng là màu nóng."),
        Question(1003, Subject.ART, "Bố cục đẹp cần?", listOf("cân đối", "rối mắt", "che hết"), 0, Difficulty.EASY, "🖼️", "Bố cục cần cân đối."),
        Question(1004, Subject.ART, "Lập phương có mấy mặt?", listOf("6", "4", "8"), 0, Difficulty.MEDIUM, "🧊", "Hình lập phương có 6 mặt."),
        Question(1005, Subject.ART, "Họa tiết thổ cẩm thường?", listOf("lặp lại", "biến mất", "không màu"), 0, Difficulty.EASY, "🧣", "Họa tiết thường lặp lại."),

        Question(1101, Subject.EXPERIENCE, "Lập kế hoạch học cần?", listOf("mục tiêu", "quên việc", "ngủ mãi"), 0, Difficulty.MEDIUM, "⭐", "Có mục tiêu để cố gắng."),
        Question(1102, Subject.EXPERIENCE, "Ở bán trú ngủ dậy nên?", listOf("gấp chăn", "vứt chăn", "chạy ra ngoài"), 0, Difficulty.EASY, "🛏️", "Gấp chăn cho gọn."),
        Question(1103, Subject.EXPERIENCE, "Trước khi ăn nên?", listOf("rửa tay", "chạy chơi", "ngủ"), 0, Difficulty.EASY, "🧼", "Rửa tay giúp sạch."),
        Question(1104, Subject.EXPERIENCE, "Làm việc nhóm cần?", listOf("lắng nghe", "chen ngang", "bỏ đi"), 0, Difficulty.MEDIUM, "🤝", "Lắng nghe để hợp tác."),
        Question(1105, Subject.EXPERIENCE, "Đồ cá nhân nên?", listOf("xếp gọn", "ném lung tung", "cho mất"), 0, Difficulty.EASY, "🎒", "Xếp gọn dễ tìm."),

        Question(1201, Subject.LOCAL_EDUCATION, "Điện Biên thuộc vùng?", listOf("Tây Bắc", "Tây Nguyên", "Nam Bộ"), 0, Difficulty.EASY, "⛰️", "Điện Biên ở vùng Tây Bắc."),
        Question(1202, Subject.LOCAL_EDUCATION, "Di tích nổi tiếng ở Điện Biên?", listOf("Chiến trường ĐBP", "Cố đô Huế", "Phố cổ Hội An"), 0, Difficulty.MEDIUM, "🏛️", "Điện Biên gắn với chiến thắng ĐBP."),
        Question(1203, Subject.LOCAL_EDUCATION, "Cánh đồng lớn ở Điện Biên?", listOf("Mường Thanh", "Sa Pa", "Hạ Long"), 0, Difficulty.MEDIUM, "🌾", "Mường Thanh là cánh đồng lớn."),
        Question(1204, Subject.LOCAL_EDUCATION, "Nhà sàn thường gắn với?", listOf("bản làng", "tàu biển", "sa mạc"), 0, Difficulty.EASY, "🏡", "Nhà sàn gần gũi bản làng."),
        Question(1205, Subject.LOCAL_EDUCATION, "Giữ rừng là để?", listOf("bảo vệ quê", "chặt hết cây", "đốt rác"), 0, Difficulty.EASY, "🌳", "Giữ rừng bảo vệ quê mình.")
    )

    fun questionsFor(subject: Subject, difficulty: Difficulty): List<Question> {
        val allForSubject = questions.filter { it.subject == subject }
        val sorted = when (difficulty) {
            Difficulty.EASY -> allForSubject.sortedBy { it.difficulty.ordinal }
            Difficulty.MEDIUM -> allForSubject.sortedByDescending { it.difficulty.ordinal }
        }
        return sorted.take(5)
    }
}

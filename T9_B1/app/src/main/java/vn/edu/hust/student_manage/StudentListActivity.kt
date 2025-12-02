package vn.edu.hust.student_manage

import android.content.Intent
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.floatingactionbutton.FloatingActionButton

class StudentListActivity : AppCompatActivity() {

    private lateinit var listView: ListView
    private lateinit var adapter: StudentListAdapter
    private lateinit var fabAddStudent: FloatingActionButton

    companion object {
        val studentList = mutableListOf<Student>()
        const val REQUEST_ADD_STUDENT = 1
        const val REQUEST_EDIT_STUDENT = 2
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_student_list)

        // Khởi tạo dữ liệu mẫu nếu danh sách rỗng
        if (studentList.isEmpty()) {
            studentList.add(Student("20200001", "Nguyễn Văn An", "0123456789", "Hà Nội"))
            studentList.add(Student("20200002", "Trần Thị Bình", "0987654321", "Hải Phòng"))
            studentList.add(Student("20200003", "Lê Văn Cường", "0912345678", "Đà Nẵng"))
            studentList.add(Student("20200004", "Phạm Thị Dung", "0945678912", "TP HCM"))
            studentList.add(Student("20200005", "Hoàng Văn Em", "0934567890", "Huế"))
        }

        listView = findViewById(R.id.listViewStudents)
        fabAddStudent = findViewById(R.id.fabAddStudent)

        adapter = StudentListAdapter(this, studentList) { position ->
            deleteStudent(position)
        }
        listView.adapter = adapter

        // Xử lý click vào item để xem chi tiết
        listView.setOnItemClickListener { _, _, position, _ ->
            val intent = Intent(this, StudentDetailActivity::class.java)
            intent.putExtra("student", studentList[position])
            intent.putExtra("position", position)
            startActivityForResult(intent, REQUEST_EDIT_STUDENT)
        }

        // Xử lý click vào FAB để thêm sinh viên
        fabAddStudent.setOnClickListener {
            val intent = Intent(this, AddStudentActivity::class.java)
            startActivityForResult(intent, REQUEST_ADD_STUDENT)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_student_list, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_add_student -> {
                val intent = Intent(this, AddStudentActivity::class.java)
                startActivityForResult(intent, REQUEST_ADD_STUDENT)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode == RESULT_OK && data != null) {
            when (requestCode) {
                REQUEST_ADD_STUDENT -> {
                    val student = data.getSerializableExtra("student") as? Student
                    student?.let {
                        studentList.add(it)
                        adapter.notifyDataSetChanged()
                        Toast.makeText(this, "Đã thêm sinh viên", Toast.LENGTH_SHORT).show()
                    }
                }
                REQUEST_EDIT_STUDENT -> {
                    val student = data.getSerializableExtra("student") as? Student
                    val position = data.getIntExtra("position", -1)
                    if (student != null && position != -1) {
                        studentList[position] = student
                        adapter.notifyDataSetChanged()
                        Toast.makeText(this, "Đã cập nhật sinh viên", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun deleteStudent(position: Int) {
        studentList.removeAt(position)
        adapter.notifyDataSetChanged()
        Toast.makeText(this, "Đã xóa sinh viên", Toast.LENGTH_SHORT).show()
    }
}

// Adapter cho danh sách sinh viên
class StudentListAdapter(
    private val context: AppCompatActivity,
    private val list: List<Student>,
    private val onDeleteClick: (Int) -> Unit
) : BaseAdapter() {

    override fun getCount(): Int = list.size

    override fun getItem(position: Int): Any = list[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view: View
        val holder: ViewHolder

        if (convertView == null) {
            view = LayoutInflater.from(context).inflate(R.layout.item_student, parent, false)
            holder = ViewHolder()
            holder.tvName = view.findViewById(R.id.tvName)
            holder.tvMSSV = view.findViewById(R.id.tvMSSV)
            holder.imgDelete = view.findViewById(R.id.imgDelete)
            view.tag = holder
        } else {
            view = convertView
            holder = view.tag as ViewHolder
        }

        val student = list[position]
        holder.tvName.text = student.name
        holder.tvMSSV.text = student.mssv

        holder.imgDelete.setOnClickListener {
            onDeleteClick(position)
        }

        return view
    }

    private class ViewHolder {
        lateinit var tvName: TextView
        lateinit var tvMSSV: TextView
        lateinit var imgDelete: ImageView
    }
}

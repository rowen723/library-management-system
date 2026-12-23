import { createApp } from './vue.esm-browser.js'

createApp({
    data() {
        return {
            books: [], categories: [], records: [],
            keyword: '', category: '', page: 1, pageSize: 6, total: 0,
            user: null, loginForm: {}, form: {},
            title: '', message: '', notice: '', timer: null,
            showRecords: false, onlyBorrowed: false, busy: false
        }
    },
    computed: {
        pages() {
            return Math.max(1, Math.ceil(this.total / this.pageSize))
        },
        shownRecords() {
            return this.onlyBorrowed ? this.records.filter(r => r.status === 0) : this.records
        }
    },
    methods: {
        // 统一带上登录令牌，并显示后端返回的错误信息
        async request(method, url, data) {
            const token = sessionStorage.getItem('token')
            const headers = token ? {Authorization: 'Bearer ' + token} : {}
            try {
                const response = await axios({method, url, headers, data})
                return response.data
            } catch (e) {
                const msg = e.response?.data?.message || '请求失败，请检查服务是否启动'
                if (e.response?.status === 401) {
                    this.logout()
                    this.open('登录')
                }
                if (this.$refs.dialog.open) {
                    this.message = msg
                } else {
                    this.tip(msg)
                }
                return null
            }
        },
        tip(text) {
            this.notice = text
            clearTimeout(this.timer)
            this.timer = setTimeout(() => this.notice = '', 2600)
        },
        open(title) {
            this.title = title
            this.message = ''
            this.loginForm = {username: '', password: ''}
            this.$refs.dialog.showModal()
        },
        async login() {
            this.busy = true
            const register = this.title === '注册'
            if (register) {
                const added = await this.request('post', '/register', this.loginForm)
                if (!added) {
                    this.busy = false
                    return
                }
            }
            const result = await this.request('post', '/login', this.loginForm)
            this.busy = false
            if (result) {
                sessionStorage.setItem('token', result.data)
                this.loginForm.password = ''
                this.$refs.dialog.close()
                await this.loadUser()
                this.tip(register ? '注册成功，已登录' : '登录成功')
            }
        },
        async loadUser() {
            const result = await this.request('get', '/user/info')
            if (result) this.user = result.data
        },
        logout() {
            sessionStorage.removeItem('token')
            this.user = null
            this.records = []
            this.showRecords = false
            this.onlyBorrowed = false
            this.$refs.dialog.close()
            this.loadBooks(this.page)
        },
        async upload(event) {
            const file = event.target.files[0]
            if (!file) return
            const data = new FormData()
            data.append('file', file)
            const result = await this.request('post', '/user/avatar', data)
            event.target.value = ''
            if (result) {
                this.user.avatar = result.data
                this.message = ''
            }
        },
        async showBooks() {
            const result = await this.request('get', '/books/categories')
            if (result) {
                this.categories = result.data
                if (!this.categories.some(c => c.category === this.category)) this.category = ''
            }
            await this.loadBooks(this.page)
            this.showRecords = false
        },
        async loadBooks(page) {
            const params = new URLSearchParams({
                page, pageSize: this.pageSize, keyword: this.keyword, category: this.category
            })
            const result = await this.request('get', '/books?' + params)
            if (result) {
                this.total = result.data.total
                if (page > this.pages) return this.loadBooks(this.pages)
                this.page = page
                this.books = result.data.rows
            }
        },
        search() {
            this.loadBooks(1)
        },
        reset() {
            this.keyword = ''
            this.category = ''
            this.search()
        },
        async borrow(book) {
            if (!this.user) return this.open('登录')
            this.busy = true
            const result = await this.request('post', '/borrow/' + book.id)
            if (result) this.tip('借阅成功，可在“我的借阅”中还书')
            await this.loadBooks(this.page)
            this.busy = false
        },
        async myRecords() {
            if (!this.user) return this.open('登录')
            const result = await this.request('get', '/borrow/records')
            if (result) {
                this.records = result.data
                this.showRecords = true
            }
        },
        async returnBook(record) {
            this.busy = true
            const result = await this.request('put', '/borrow/' + record.id + '/return')
            if (result) this.tip('已归还《' + record.bookName + '》')
            await this.myRecords()
            this.busy = false
        },
        formatTime(time) {
            return time ? time.replace('T', ' ').slice(0, 16) : '—'
        },
        editBook(book) {
            // 复制一份，点取消时表格里的内容不会跟着变
            this.form = book ? {...book} : {name: '', author: '', category: '', stock: 1}
            this.open(book ? '修改图书' : '添加图书')
        },
        async saveBook() {
            const id = this.form.id
            this.busy = true
            const result = await this.request(id ? 'put' : 'post', id ? '/books/' + id : '/books', this.form)
            this.busy = false
            if (result) {
                this.$refs.dialog.close()
                this.tip('保存成功')
                if (!id) {
                    this.page = 1
                    this.keyword = ''
                    this.category = ''
                }
                this.showBooks()
            }
        },
        async removeBook(book) {
            if (!confirm('确定删除《' + book.name + '》吗？')) return
            const result = await this.request('delete', '/books/' + book.id)
            if (result) {
                this.tip('已删除')
                this.showBooks()
            }
        }
    },
    mounted() {
        this.showBooks()
        if (sessionStorage.getItem('token')) this.loadUser()
    }
}).mount('#app')

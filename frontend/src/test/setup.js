import '@testing-library/jest-dom/vitest'
import { cleanup, configure } from '@testing-library/react'
import { afterEach, vi } from 'vitest'

// O jsdom não implementa rolagem.
window.scrollTo = vi.fn()

// As páginas são importadas sob demanda, o que passa de 1 segundo com o computador ocupado.
configure({ asyncUtilTimeout: 5000 })

afterEach(cleanup)
